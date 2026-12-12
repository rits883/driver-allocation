package com.loginext.challenge.driverAllocation.domain.entity;


import com.loginext.challenge.driverAllocation.utils.NotificationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor
@Table(name = "allocation_notification_outbox")
public class AllocationNotificationOutboxEntity {

    @Id
    @Column(name = "notification_id")
    private UUID notificationId;

    @Column(name = "event_id", nullable = false)
    private UUID eventId;

    @Column(name = "order_reference", nullable = false)
    private String orderReference;

    @Column(nullable = false)
    private String channel;

    @Column(name = "idempotency_key", nullable = false)
    private String idempotencyKey;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationStatus status;

    @Column(name = "delivery_attempts", nullable = false)
    private int deliveryAttempts;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "next_retry_at", nullable = false)
    private Instant nextRetryAt;

    @Column(name = "submitted_at")
    private Instant submittedAt;

    @Column(name = "provider_message_id")
    private String providerMessageId;

    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;


    public void incrementDeliveryAttempts() {

        validatePending();

        this.deliveryAttempts++;
    }

    public void markSubmitted(String providerMessageId) {

        validatePending();

        this.status = NotificationStatus.SUBMITTED;
        this.providerMessageId = providerMessageId;
        this.submittedAt = Instant.now();
        this.lastError = null;
    }

    public void scheduleRetry(
            String error,
            Instant retryAt) {

        validatePending();

        this.lastError = error;
        this.nextRetryAt = retryAt;
    }

    public void markFailed(String error) {

        validatePending();

        this.status = NotificationStatus.FAILED;
        this.lastError = error;
    }

    private void validatePending() {

        if (status != NotificationStatus.PENDING) {

            throw new IllegalStateException(
                    "Notification is not pending"
            );
        }
    }
}
