package com.loginext.challenge.driverAllocation.service;

import com.loginext.challenge.driverAllocation.kafka.events.AllocationOutcomeEvent;
import com.loginext.challenge.driverAllocation.kafka.recovery.DltRecoveryCompletionService;
import com.loginext.challenge.driverAllocation.notification.recovery.NotificationRecoveryService;
import com.loginext.challenge.driverAllocation.repository.AllocationInboxRepository;
import com.loginext.challenge.driverAllocation.repository.AllocationNotificationOutboxRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AllocationNotificationService {

    public static final String CONSUMER_NAME = "allocation-notification";

    private static final String CHANNEL = "SMS";

    private final AllocationInboxRepository inboxRepository;

    private final AllocationNotificationOutboxRepository notificationOutboxRepository;

    private final NotificationRecoveryService notificationRecoveryService;

    private final DltRecoveryCompletionService recoveryCompletionService;

    @Transactional
    public void process(AllocationOutcomeEvent event, String payload, Optional<UUID> recoveryId) {

        int inboxInserted = inboxRepository.insertIfAbsent(CONSUMER_NAME, event.eventId());

        if (!"DRIVER_ALLOCATED".equals(event.eventType())) {

            recoveryId.ifPresent(id -> recoveryCompletionService.markRecovered(id, event.eventId()));

            return;
        }

        if (inboxInserted == 1) {

            String idempotencyKey = CONSUMER_NAME + ":" + event.eventId() + ":" + CHANNEL;


            notificationOutboxRepository.insertIfAbsent(UUID.randomUUID(), event.eventId(), event.orderReference(), CHANNEL, idempotencyKey, payload);
        }

        if (recoveryId.isEmpty()) {
            return;
        }

        var notification = notificationOutboxRepository.findByEventIdAndChannelForUpdate(event.eventId(), CHANNEL).orElseThrow(() -> new IllegalStateException("Notification task not found: " + event.eventId()));

        notificationRecoveryService.associate(recoveryId.get(), notification);
    }
}