package com.loginext.challenge.driverAllocation.service;

import com.loginext.challenge.driverAllocation.kafka.events.AllocationOutcomeEvent;
import com.loginext.challenge.driverAllocation.repository.AllocationInboxRepository;
import com.loginext.challenge.driverAllocation.repository.AllocationNotificationOutboxRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AllocationNotificationService {

    public static final String CONSUMER_NAME = "allocation-notification";

    private static final String CHANNEL = "SMS";

    private final AllocationInboxRepository inboxRepository;

    private final AllocationNotificationOutboxRepository notificationOutboxRepository;


    @Transactional
    public void process(AllocationOutcomeEvent event, String payload) {

        int inboxInserted = inboxRepository.insertIfAbsent(CONSUMER_NAME, event.eventId());

        if (inboxInserted == 0) {

            log.info("Duplicate notification event ignored: " + "eventId={}", event.eventId());

            return;
        }

        if (!"DRIVER_ALLOCATED".equals(event.eventType())) {

            log.info("Notification not required: order={}", event.orderReference());

            return;
        }

        String idempotencyKey = CONSUMER_NAME + ":" + event.eventId() + ":" + CHANNEL;

        UUID notificationId = UUID.randomUUID();

        int inserted = notificationOutboxRepository.insertIfAbsent(notificationId, event.eventId(), event.orderReference(), CHANNEL, idempotencyKey, payload);

        if (inserted == 0) {

            log.info("Notification already registered: " + "eventId={}, channel={}", event.eventId(), CHANNEL);

            return;
        }

        log.info("Notification registered: " + "notificationId={}, eventId={}, channel={}", notificationId, event.eventId(), CHANNEL);
    }
}