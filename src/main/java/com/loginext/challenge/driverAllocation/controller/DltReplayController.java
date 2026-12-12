package com.loginext.challenge.driverAllocation.controller;

import com.loginext.challenge.driverAllocation.dto.DltReplayRequest;
import com.loginext.challenge.driverAllocation.kafka.recovery.DltReplayService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.Map;

@RestController
@Profile("local")
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "allocation.kafka",
        name = "enabled",
        havingValue = "true"
)
@RequestMapping("/internal/kafka/dlt")
public class DltReplayController {


    private final DltReplayService replayService;

    @PostMapping("/replay")
    public ResponseEntity<Map<String, Object>> replay(@Valid @RequestBody
                                    DltReplayRequest request){

        var response = replayService.replay(
                request.partition(),
                request.offset()
        );

        return ResponseEntity.accepted()
                .body(response);
    }




}
