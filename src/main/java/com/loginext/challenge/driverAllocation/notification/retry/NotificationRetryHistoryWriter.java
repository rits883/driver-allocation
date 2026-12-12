package com.loginext.challenge.driverAllocation.notification.retry;

import com.loginext.challenge.driverAllocation.domain.entity.AllocationNotificationOutboxEntity;

import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class NotificationRetryHistoryWriter {

    private final JdbcTemplate jdbcTemplate;

    @Transactional(propagation = Propagation.MANDATORY)
    public void record(UUID retryId, AllocationNotificationOutboxEntity notification, String requestedBy, String reason) {

        jdbcTemplate.update("""
                INSERT INTO allocation_notification_retry_history (
                    retry_id,
                    notification_id,
                    requested_by,
                    reason,
                    previous_delivery_attempts,
                    previous_cycle_attempts,
                    previous_failure_type,
                    previous_error
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """, retryId, notification.getNotificationId(), requestedBy, reason, notification.getDeliveryAttempts(), notification.getCycleAttempts(), notification.getLastFailureType() == null ? null : notification.getLastFailureType().name(), notification.getLastError());
    }
}