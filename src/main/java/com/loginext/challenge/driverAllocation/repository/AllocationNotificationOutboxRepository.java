package com.loginext.challenge.driverAllocation.repository;

import com.loginext.challenge.driverAllocation.domain.entity.AllocationNotificationOutboxEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AllocationNotificationOutboxRepository extends JpaRepository<AllocationNotificationOutboxEntity, UUID> {

    @Modifying
    @Transactional(propagation = Propagation.MANDATORY)
    @Query(value = """
        INSERT INTO allocation_notification_outbox (
            notification_id,
            event_id,
            order_reference,
            channel,
            idempotency_key,
            payload
        )
        VALUES (
            :notificationId,
            :eventId,
            :orderReference,
            :channel,
            :idempotencyKey,
            :payload
        )
        ON CONFLICT (event_id, channel)
        DO NOTHING
        """, nativeQuery = true)
    int insertIfAbsent(
            @Param("notificationId") UUID notificationId,
            @Param("eventId") UUID eventId,
            @Param("orderReference") String orderReference,
            @Param("channel") String channel,
            @Param("idempotencyKey") String idempotencyKey,
            @Param("payload") String payload
    );

    @Query(value = """
            SELECT *
            FROM allocation_notification_outbox
            WHERE status = 'PENDING'
              AND next_retry_at <= CURRENT_TIMESTAMP
            ORDER BY next_retry_at,
                     created_at,
                     notification_id
            LIMIT :batchSize
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<AllocationNotificationOutboxEntity> findPendingForUpdate(@Param("batchSize") int batchSize);


    Optional<AllocationNotificationOutboxEntity> findByEventIdAndChannel(UUID eventId, String channel);
}
