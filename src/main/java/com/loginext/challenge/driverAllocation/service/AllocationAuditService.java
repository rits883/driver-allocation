package com.loginext.challenge.driverAllocation.service;

import com.loginext.challenge.driverAllocation.domain.entity.AllocationAuditEntity;
import com.loginext.challenge.driverAllocation.kafka.events.AllocationOutcomeEvent;
import com.loginext.challenge.driverAllocation.repository.AllocationAuditRepository;
import com.loginext.challenge.driverAllocation.repository.AllocationInboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
@RequiredArgsConstructor
public class AllocationAuditService {

    public static final String CONSUMER_NAME =
            "allocation-audit";

    private final AllocationInboxRepository inboxRepository;

    private final AllocationAuditRepository auditRepository;

    @Transactional
    public void process( AllocationOutcomeEvent event,
                         String payload){

        int inserted = inboxRepository.insertIfAbsent(
                CONSUMER_NAME,
                event.eventId()
        );

        if (inserted == 0) {

            log.info(
                    "Skipping duplicate eventId={}",
                    event.eventId()
            );

            return;
        }

        AllocationAuditEntity audit =
                new AllocationAuditEntity(
                        event.eventId(),
                        event.orderReference(),
                        event.eventType(),
                        payload
                );

        auditRepository.save(audit);

        log.info(
                "Audit record prepared eventId={}, order={}",
                event.eventId(),
                event.orderReference()
        );


    }



}
