package com.loginext.challenge.driverAllocation.kafka.outbox;

import com.loginext.challenge.driverAllocation.domain.entity.AllocationOutboxEntity;
import com.loginext.challenge.driverAllocation.kafka.events.AllocationEventCodec;
import com.loginext.challenge.driverAllocation.kafka.events.AllocationOutcomeEvent;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AllocationOutboxWriter {

    private final EntityManager entityManager;
    private final AllocationEventCodec codec;


    @Transactional(propagation = Propagation.MANDATORY)
    public void record(AllocationOutcomeEvent event) {

        AllocationOutboxEntity outbox =
                new AllocationOutboxEntity(
                        event.eventId(),
                        event.orderReference(),
                        codec.encode(event)
                );

        entityManager.persist(outbox);
    }
}
