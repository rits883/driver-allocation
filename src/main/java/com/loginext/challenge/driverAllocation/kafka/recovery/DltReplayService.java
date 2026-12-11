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


    private final KafkaTemplate<String, String> kafkaTemplate;


    private final Set<String> replayRequests = ConcurrentHashMap.newKeySet();


    public Map<String, Object> replay(int partition, long offset) {

        if (partition < 0 || offset < 0) {
            throw new IllegalArgumentException("Invalid partition or offset");
        }

        var record = reader.read(DLT_TOPIC, partition, offset);
        if (!(record.key() instanceof String key) || !(record.value() instanceof String payload)) {

            throw new IllegalArgumentException("Invalid DLT record");
        }

        var event = codec.decode(key, payload);

        String replayKey = DLT_TOPIC + ":" + partition + ":" + offset;

        if (!replayRequests.add(replayKey)) {

            throw new IllegalStateException("Replay already requested: " + replayKey);
        }

        try {

            var result = kafkaTemplate.send(AllocationKafkaConfig.ALLOCATION_TOPIC, key, payload).get(15, TimeUnit.SECONDS);

            var metadata = result.getRecordMetadata();

            log.info("DLT replay published: eventId={}, topic={}, " + "partition={}, offset={}", event.eventId(), metadata.topic(), metadata.partition(), metadata.offset());

            return Map.of("eventId", event.eventId(), "status", "PUBLISHED", "partition", metadata.partition(), "offset", metadata.offset());

        } catch (InterruptedException ex) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException("Replay interrupted; verify publication", ex);

        } catch (Exception ex) {

            throw new IllegalStateException("Replay outcome uncertain; verify publication", ex);
        }
    }


}
