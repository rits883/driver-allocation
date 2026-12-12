package com.loginext.challenge.driverAllocation.notification.retry;

import com.loginext.challenge.driverAllocation.domain.entity.AllocationNotificationOutboxEntity;
import com.loginext.challenge.driverAllocation.utils.NotificationStatus;
import com.loginext.challenge.driverAllocation.utils.PublicationFailureType;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class NotificationRetryPolicy {

    private final int maxManualRetries;

    public NotificationRetryPolicy(
            @Value("${allocation.notification.max-manual-retries:3}")
            int maxManualRetries) {

        if (maxManualRetries < 0) {
            throw new IllegalArgumentException(
                    "Maximum manual retries cannot be negative"
            );
        }

        this.maxManualRetries = maxManualRetries;
    }

    public void validate(
            AllocationNotificationOutboxEntity notification) {

        if (notification.getStatus()
                != NotificationStatus.FAILED) {

            throw new IllegalStateException(
                    "Notification is not failed"
            );
        }

        if (notification.getManualRetryCount()
                >= maxManualRetries) {

            throw new IllegalStateException(
                    "Manual retry limit exhausted"
            );
        }

        if (notification.getLastFailureType()
                != PublicationFailureType.RETRIABLE) {

            throw new IllegalStateException(
                    "Notification requires investigation " +
                            "before manual retry"
            );
        }
    }
}