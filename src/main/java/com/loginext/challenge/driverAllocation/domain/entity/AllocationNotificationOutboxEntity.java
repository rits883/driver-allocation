package com.loginext.challenge.driverAllocation.domain.entity;


import com.loginext.challenge.driverAllocation.utils.NotificationStatus;
import com.loginext.challenge.driverAllocation.utils.PublicationFailureType;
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


    @Column(name = "cycle_attempts", nullable = false)
    private int cycleAttempts;

    @Column(name = "manual_retry_count", nullable = false)
    private int manualRetryCount;

    @Enumerated(EnumType.STRING)
    @Column(name = "last_failure_type", length = 30)
    private PublicationFailureType lastFailureType;

    public void incrementDeliveryAttempts() {

        validatePending();

        this.deliveryAttempts++;
        this.cycleAttempts++;
    }

    public void markSubmitted(String providerMessageId) {

        validatePending();

        if (providerMessageId == null || providerMessageId.isBlank()) {

            throw new IllegalArgumentException("Provider message ID is required");
        }

        this.status = NotificationStatus.SUBMITTED;
        this.providerMessageId = providerMessageId;
        this.submittedAt = Instant.now();

        this.lastFailureType = null;
        this.lastError = null;
    }

    public void scheduleRetry(PublicationFailureType failureType, String error, Instant retryAt) {

        validatePending();

        if (failureType == null || retryAt == null) {

            throw new IllegalArgumentException("Failure type and retry time are required");
        }

        this.lastFailureType = failureType;
        this.lastError = error;
        this.nextRetryAt = retryAt;
    }

    public void markFailed(PublicationFailureType failureType, String error) {

        validatePending();

        if (failureType == null) {
            throw new IllegalArgumentException("Failure type is required");
        }

        this.status = NotificationStatus.FAILED;
        this.lastFailureType = failureType;
        this.lastError = error;
    }

    private void validatePending() {

        if (status != NotificationStatus.PENDING) {

            throw new IllegalStateException("Notification is not pending");
        }
    }

    public void requestManualRetry() {

        if (status != NotificationStatus.FAILED) {

            throw new IllegalStateException("Only failed notifications can be retried");
        }

        this.status = NotificationStatus.PENDING;

        this.cycleAttempts = 0;

        this.manualRetryCount++;

        this.nextRetryAt = Instant.now();

        this.lastFailureType = null;
        this.lastError = null;
    }
}
