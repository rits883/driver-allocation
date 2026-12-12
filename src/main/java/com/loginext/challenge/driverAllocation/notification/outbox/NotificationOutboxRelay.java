package com.loginext.challenge.driverAllocation.notification.outbox;

import com.loginext.challenge.driverAllocation.domain.entity.AllocationNotificationOutboxEntity;
import com.loginext.challenge.driverAllocation.kafka.recovery.RecoveryRetryPolicy;
import com.loginext.challenge.driverAllocation.notification.exception.NotificationProviderException;
import com.loginext.challenge.driverAllocation.notification.provider.NotificationProvider;
import com.loginext.challenge.driverAllocation.notification.provider.NotificationRequest;
import com.loginext.challenge.driverAllocation.notification.provider.NotificationResult;
import com.loginext.challenge.driverAllocation.notification.recovery.NotificationRecoveryService;
import com.loginext.challenge.driverAllocation.repository.AllocationNotificationOutboxRepository;
import com.loginext.challenge.driverAllocation.utils.PublicationFailureType;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "allocation.notification", name = "enabled", havingValue = "true")
public class NotificationOutboxRelay {

    private final AllocationNotificationOutboxRepository repository;

    private final NotificationProvider notificationProvider;

    private final RecoveryRetryPolicy retryPolicy;

    private final NotificationRecoveryService notificationRecoveryService;


    @Scheduled(fixedDelayString = "${allocation.notification.poll-ms:1000}")
    @Transactional
    public void publishPendingNotifications() {

        var notifications = repository.findPendingForUpdate(1);

        if (notifications.isEmpty()) {
            return;
        }

        var notification = notifications.get(0);

        notification.incrementDeliveryAttempts();

        NotificationRequest request = new NotificationRequest(notification.getNotificationId(), notification.getEventId(), notification.getOrderReference(), notification.getChannel(), notification.getIdempotencyKey(), notification.getPayload());

        NotificationResult result;

        try {

            result = notificationProvider.send(request);

        } catch (NotificationProviderException ex) {

            handleFailure(notification, ex);

            return;
        }

        notification.markSubmitted(result.providerMessageId());

        notificationRecoveryService.completeRecoveries(notification);

        log.info("Notification submitted: notificationId={}, " + "eventId={}, providerMessageId={}", notification.getNotificationId(), notification.getEventId(), result.providerMessageId());
    }


    private void handleFailure(AllocationNotificationOutboxEntity notification, NotificationProviderException exception) {

        PublicationFailureType failureType = exception.getFailureType();

        String error = failureType + ": " + exception.getMessage();

        int attempts = notification.getCycleAttempts();

        if (failureType == PublicationFailureType.UNKNOWN) {

            throw new IllegalStateException("Unclassified notification failure", exception);
        }

        if (failureType == PublicationFailureType.NON_RETRIABLE || retryPolicy.isExhausted(attempts)) {

            notification.markFailed(failureType, error);

            notificationRecoveryService.failRecoveries(notification, error);

            log.error("Notification submission stopped: " + "notificationId={}, cycleAttempts={}, " + "totalAttempts={}, failureType={}", notification.getNotificationId(), attempts, notification.getDeliveryAttempts(), failureType, exception);

            return;
        }

        Instant nextRetryAt = Instant.now().plus(retryPolicy.calculateBackoff(attempts));

        notification.scheduleRetry(failureType, error, nextRetryAt);

        log.warn("Notification retry scheduled: " + "notificationId={}, cycleAttempts={}, " + "totalAttempts={}, nextRetryAt={}, failureType={}", notification.getNotificationId(), attempts, notification.getDeliveryAttempts(), nextRetryAt, failureType);

    }
}