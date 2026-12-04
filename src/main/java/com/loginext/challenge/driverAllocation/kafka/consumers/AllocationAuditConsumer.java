package com.loginext.challenge.driverAllocation.kafka.consumers;

import com.loginext.challenge.driverAllocation.kafka.config.AllocationKafkaConfig;
import com.loginext.challenge.driverAllocation.kafka.events.AllocationEventCodec;
import com.loginext.challenge.driverAllocation.kafka.events.AllocationOutcomeEvent;
import com.loginext.challenge.driverAllocation.service.AllocationAuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "allocation.kafka",
        name = "enabled",
        havingValue = "true"
)
public class AllocationAuditConsumer {

    private final AllocationEventCodec codec;
    private final AllocationAuditService auditService;

    @KafkaListener(
            topics = AllocationKafkaConfig.ALLOCATION_TOPIC,
            groupId = AllocationAuditService.CONSUMER_NAME,
            containerFactory = "allocationAuditKafkaListenerContainerFactory"
    )
    public void  consume (ConsumerRecord<String, String> record){

        log.info(
                "Received key={}, partition={}, offset={}",
                record.key(),
                record.partition(),
                record.offset()
        );

        AllocationOutcomeEvent event =
                codec.decode(
                        record.key(),
                        record.value()
                );

        auditService.process(event, record.value());
    }






}
