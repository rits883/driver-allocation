package com.loginext.challenge.driverAllocation.controller;

import com.loginext.challenge.driverAllocation.kafka.config.AllocationKafkaConfig;
import com.loginext.challenge.driverAllocation.kafka.monitoring.FailedEventPage;
import com.loginext.challenge.driverAllocation.kafka.monitoring.FailedEventResponse;
import com.loginext.challenge.driverAllocation.kafka.monitoring.FailedEventQueryService;
import com.loginext.challenge.driverAllocation.kafka.recovery.DltReplayService;

import lombok.RequiredArgsConstructor;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@Profile("local")
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "allocation.kafka",
        name = "enabled",
        havingValue = "true"
)
@RequestMapping("/internal/kafka/dlt/failures")
public class FailedEventController {

    private final FailedEventQueryService queryService;

    private final DltReplayService replayService;


    @GetMapping
    public ResponseEntity<FailedEventPage> search(

            @RequestParam(required = false)
            String orderReference,

            @RequestParam(required = false)
            String recoveryStatus,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size) {

        try {

            return ResponseEntity.ok(
                    queryService.search(
                            orderReference,
                            recoveryStatus,
                            page,
                            size
                    )
            );

        } catch (IllegalArgumentException ex) {

            return ResponseEntity.badRequest().build();
        }
    }


    @GetMapping("/{failedEventId}")
    public ResponseEntity<FailedEventResponse> findById(
            @PathVariable UUID failedEventId) {

        return ResponseEntity.of(
                queryService.findById(failedEventId)
        );
    }


    @PostMapping("/{failedEventId}/replay")
    public ResponseEntity<Map<String, Object>> replay(
            @PathVariable UUID failedEventId) {

        var result =
                queryService.findById(failedEventId);

        if (result.isEmpty()) {

            return ResponseEntity.notFound().build();
        }

        var failure = result.get();

        if (!failure.payloadValid()) {

            return ResponseEntity.badRequest().body(
                    Map.of(
                            "message",
                            "Invalid payload requires investigation"
                    )
            );
        }

        if (!AllocationKafkaConfig.ALLOCATION_NOTIFICATION_DLT
                .equals(failure.dltTopic())) {

            return ResponseEntity.badRequest().body(
                    Map.of(
                            "message",
                            "Unsupported DLT topic"
                    )
            );
        }

        if (!"NOT_REQUESTED".equals(
                failure.recoveryStatus())) {

            return ResponseEntity.status(409).body(
                    Map.of(
                            "message",
                            "Recovery already requested"
                    )
            );
        }

        return ResponseEntity.accepted().body(
                replayService.replay(
                        failure.dltPartition(),
                        failure.dltOffset()
                )
        );
    }
}