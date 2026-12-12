package com.loginext.challenge.driverAllocation.kafka.consumers;

import com.loginext.challenge.driverAllocation.exception.InvalidAllocationEventException;
import com.loginext.challenge.driverAllocation.kafka.config.AllocationKafkaConfig;
import com.loginext.challenge.driverAllocation.kafka.config.AllocationKafkaHeaders;
import com.loginext.challenge.driverAllocation.kafka.events.AllocationEventCodec;
import com.loginext.challenge.driverAllocation.kafka.events.AllocationOutcomeEvent;
import com.loginext.challenge.driverAllocation.kafka.monitoring.FailedEventMonitoringService;
import com.loginext.challenge.driverAllocation.kafka.monitoring.FailedEventRecord;
import com.loginext.challenge.driverAllocation.kafka.monitoring.KafkaDltHeaderReader;
import com.loginext.challenge.driverAllocation.service.AllocationNotificationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "allocation.kafka", name = "enabled", havingValue = "true")
public class AllocationNotificationDltConsumer {

    private final AllocationEventCodec codec;

    private final FailedEventMonitoringService monitoringService;

    @KafkaListener(topics = AllocationKafkaConfig.ALLOCATION_NOTIFICATION_DLT, groupId = "allocation-notification-dlt-monitor", containerFactory = "dltMonitoringContainerFactory")
    public void consume(ConsumerRecord<String, String> record) {

        AllocationOutcomeEvent event = null;

        try {

            event = codec.decode(record.key(), record.value());

        } catch (InvalidAllocationEventException ex) {

            log.warn("Invalid payload in DLT: " + "topic={}, partition={}, offset={}", record.topic(), record.partition(), record.offset());
        }

        var headers = record.headers();

        FailedEventRecord failedEvent = new FailedEventRecord(

                UUID.randomUUID(),

                event == null ? null : event.eventId(),

                AllocationNotificationService.CONSUMER_NAME,

                event == null ? null : event.orderReference(),

                record.topic(),

                record.partition(),

                record.offset(),

                KafkaDltHeaderReader.readString(headers, KafkaHeaders.DLT_ORIGINAL_TOPIC),

                KafkaDltHeaderReader.readInteger(headers, KafkaHeaders.DLT_ORIGINAL_PARTITION),

                KafkaDltHeaderReader.readLong(headers, KafkaHeaders.DLT_ORIGINAL_OFFSET),

                KafkaDltHeaderReader.readUuid(headers, AllocationKafkaHeaders.RECOVERY_ID),

                KafkaDltHeaderReader.readString(headers, KafkaHeaders.DLT_EXCEPTION_FQCN),

                KafkaDltHeaderReader.readString(headers, KafkaHeaders.DLT_EXCEPTION_MESSAGE),

                event != null);

        monitoringService.register(failedEvent);
    }
}