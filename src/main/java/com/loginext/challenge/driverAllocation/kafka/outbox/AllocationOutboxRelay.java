package com.loginext.challenge.driverAllocation.kafka.outbox;

import com.loginext.challenge.driverAllocation.kafka.config.AllocationKafkaConfig;
import com.loginext.challenge.driverAllocation.domain.entity.AllocationOutboxEntity;
import com.loginext.challenge.driverAllocation.repository.AllocationOutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "allocation.kafka",
        name = "enabled",
        havingValue ="true"
)
public class AllocationOutboxRelay {

    private final AllocationOutboxRepository repository;

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(
            fixedDelayString = "${allocation.kafka.poll-ms:1000}"
    )
    @Transactional
    public  void publishPendingEvents(){

        List<AllocationOutboxEntity> events = repository.findPendingEventsForUpdate(1);

        if(events.isEmpty()){
            return;
        }
        AllocationOutboxEntity event = events.get(0);
        try{
            var result = kafkaTemplate.send(
                    AllocationKafkaConfig.ALLOCATION_TOPIC,
                    event.getOrderReference(),
                    event.getPayload()
            ).get(15, TimeUnit.SECONDS);

            event.markPublished();

            log.info(
                    "Kafka acknowledged eventId={}, key={}, " +
                            "partition={}, offset={}",
                    event.getEventId(),
                    event.getOrderReference(),
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset()
            );

        }
        catch (InterruptedException ex){

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Outbox publication interrupted", ex
            );


        }
        catch (ExecutionException | TimeoutException ex) {

            throw new IllegalStateException(
                    "Outbox publication failed: "
                            + event.getEventId(),
                    ex
            );
        }

    }
}
