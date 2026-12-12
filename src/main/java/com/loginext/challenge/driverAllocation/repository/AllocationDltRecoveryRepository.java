package com.loginext.challenge.driverAllocation.repository;

import com.loginext.challenge.driverAllocation.domain.entity.AllocationDltRecoveryEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AllocationDltRecoveryRepository extends JpaRepository<AllocationDltRecoveryEntity, UUID> {



    @Modifying
    @Query(value = """
            INSERT INTO allocation_dlt_recovery (
                recovery_id,
                event_id,
                dlt_topic,
                dlt_partition,
                dlt_offset,
                order_reference,
                payload,
                requested_by
            )
            VALUES (
                :recoveryId,
                :eventId,
                :dltTopic,
                :dltPartition,
                :dltOffset,
                :orderReference,
                :payload,
                :requestedBy
            )
            ON CONFLICT (
                dlt_topic,
                dlt_partition,
                dlt_offset
            )
            DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("recoveryId") UUID recoveryId,
            @Param("eventId") UUID eventId,
            @Param("dltTopic") String dltTopic,
            @Param("dltPartition") int dltPartition,
            @Param("dltOffset") long dltOffset,
            @Param("orderReference") String orderReference,
            @Param("payload") String payload,
            @Param("requestedBy") String requestedBy
    );

    @Query(value = """
        SELECT *
        FROM allocation_dlt_recovery
        WHERE status = 'PENDING'
          AND next_retry_at <= CURRENT_TIMESTAMP
        ORDER BY next_retry_at,
                 requested_at,
                 recovery_id
        LIMIT :batchSize
        FOR UPDATE SKIP LOCKED
        """, nativeQuery = true)
    List<AllocationDltRecoveryEntity> findPendingForUpdate(
            @Param("batchSize") int batchSize
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r
        FROM AllocationDltRecoveryEntity r
        WHERE r.recoveryId = :recoveryId
        """)
    Optional<AllocationDltRecoveryEntity> findByIdForUpdate(
            @Param("recoveryId") UUID recoveryId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r
        FROM AllocationDltRecoveryEntity r
        WHERE r.notificationId = :notificationId
        ORDER BY r.recoveryId
        """)
    List<AllocationDltRecoveryEntity>
    findByNotificationIdForUpdate(
            @Param("notificationId") UUID notificationId
    );
}
