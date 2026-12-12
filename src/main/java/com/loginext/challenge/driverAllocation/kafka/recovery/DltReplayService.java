package com.loginext.challenge.driverAllocation.kafka.recovery;

import com.loginext.challenge.driverAllocation.kafka.config.AllocationKafkaConfig;
import com.loginext.challenge.driverAllocation.kafka.events.AllocationEventCodec;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@Profile("local")
@RequiredArgsConstructor
public class DltReplayService {


    private static final String DLT_TOPIC = "driver-allocation-events.notification.DLT";

    private final DltRecordReader reader;


    private final AllocationEventCodec codec;


    private final DltRecoveryWriter recoveryWriter;

    public Map<String, Object> replay(int partition, long offset) {

        if (partition < 0 || offset < 0) {
            throw new IllegalArgumentException("Invalid partition or offset");
        }

        var record = reader.read(DLT_TOPIC, partition, offset);
        if (!(record.key() instanceof String key) || !(record.value() instanceof String payload)) {

            throw new IllegalArgumentException("Invalid DLT record");
        }

        var event = codec.decode(key, payload);

        DltRecoveryCommand command =
                new DltRecoveryCommand(
                        UUID.randomUUID(),
                        event.eventId(),
                        record.topic(),
                        record.partition(),
                        record.offset(),
                        event.orderReference(),
                        payload,
                        "local-operator"
                );

        UUID recoveryId =
                recoveryWriter.enqueue(command);

        log.info(
                "Recovery requested: recoveryId={}, " +
                        "eventId={}, partition={}, offset={}",
                recoveryId,
                event.eventId(),
                partition,
                offset
        );

        return Map.of(
                "recoveryId", recoveryId,
                "eventId", event.eventId(),
                "status", "PENDING",
                "partition", partition,
                "offset", offset
        );

    }


}
