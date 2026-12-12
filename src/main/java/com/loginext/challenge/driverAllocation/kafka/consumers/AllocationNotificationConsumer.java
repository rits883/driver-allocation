package com.loginext.challenge.driverAllocation.kafka.consumers;

import com.loginext.challenge.driverAllocation.exception.InvalidAllocationEventException;
import com.loginext.challenge.driverAllocation.kafka.config.AllocationKafkaConfig;
import com.loginext.challenge.driverAllocation.kafka.config.AllocationKafkaHeaders;
import com.loginext.challenge.driverAllocation.kafka.events.AllocationEventCodec;
import com.loginext.challenge.driverAllocation.kafka.events.AllocationOutcomeEvent;
import com.loginext.challenge.driverAllocation.kafka.recovery.DltRecoveryCompletionService;
import com.loginext.challenge.driverAllocation.service.AllocationNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "allocation.kafka", name = "enabled", havingValue = "true")
public class AllocationNotificationConsumer {


    private final AllocationEventCodec codec;

    private final AllocationNotificationService notificationService;

    private final DltRecoveryCompletionService recoveryCompletionService;


    @RetryableTopic(attempts = "4", backOff = @BackOff(delay = 5000, multiplier = 2, maxDelay = 20000), kafkaTemplate = "kafkaTemplate", retryTopicSuffix = ".notification.retry", dltTopicSuffix = ".notification.DLT", autoCreateTopics = "true", numPartitions = "${allocation.kafka.partitions:3}", replicationFactor = "${allocation.kafka.replication-factor:1}", exclude = InvalidAllocationEventException.class, autoStartDltHandler = "false")
    @KafkaListener(topics = AllocationKafkaConfig.ALLOCATION_TOPIC, groupId = AllocationNotificationService.CONSUMER_NAME, containerFactory = "kafkaListenerContainerFactory")
    public void consume(ConsumerRecord<String, String> record) {

        log.info("Notification received: topic={}, key={}, " + "partition={}, offset={}", record.topic(), record.key(), record.partition(), record.offset());

        AllocationOutcomeEvent event = codec.decode(record.key(), record.value());

        Optional<UUID> recoveryId = extractRecoveryId(record);

        notificationService.process(event, record.value());

        recoveryId.ifPresent(id -> recoveryCompletionService.markRecovered(id, event.eventId()));
    }

    private Optional<UUID> extractRecoveryId(ConsumerRecord<String, String> record) {

        var header = record.headers().lastHeader(AllocationKafkaHeaders.RECOVERY_ID);

        if (header == null) {
            return Optional.empty();
        }

        if (header.value() == null) {
            throw new InvalidAllocationEventException("Recovery ID header contains no value", null);
        }

        try {

            String value = new String(header.value(), StandardCharsets.UTF_8);

            return Optional.of(UUID.fromString(value));

        } catch (IllegalArgumentException ex) {

            throw new InvalidAllocationEventException("Invalid recovery ID header", ex);
        }
    }


}
