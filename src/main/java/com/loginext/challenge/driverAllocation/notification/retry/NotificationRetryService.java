package com.loginext.challenge.driverAllocation.notification.retry;

import com.loginext.challenge.driverAllocation.repository.AllocationNotificationOutboxRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationRetryService {

    private final AllocationNotificationOutboxRepository repository;

    private final NotificationRetryPolicy retryPolicy;

    private final NotificationRetryHistoryWriter historyWriter;

    @Transactional
    public UUID requestRetry(UUID notificationId, String requestedBy, String reason) {

        if (requestedBy == null || requestedBy.isBlank() || requestedBy.length() > 100) {

            throw new IllegalArgumentException("Valid operator identity is required");
        }

        if (reason == null || reason.isBlank()) {

            throw new IllegalArgumentException("Retry reason is required");
        }

        var notification = repository.findByIdForUpdate(notificationId).orElseThrow(() -> new IllegalArgumentException("Notification not found: " + notificationId));

        retryPolicy.validate(notification);

        UUID retryId = UUID.randomUUID();

        historyWriter.record(retryId, notification, requestedBy, reason);

        notification.requestManualRetry();

        log.info("Manual notification retry registered: " + "retryId={}, notificationId={}, requestedBy={}", retryId, notificationId, requestedBy);

        return retryId;
    }
}