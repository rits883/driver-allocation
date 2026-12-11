package com.loginext.challenge.driverAllocation.repository;

import com.loginext.challenge.driverAllocation.domain.entity.AllocationOutboxEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AllocationOutboxRepository  extends JpaRepository<AllocationOutboxEntity, UUID> {

    @Query(value = """
            SELECT *
            FROM allocation_outbox
            WHERE published_at IS NULL
            ORDER BY created_at, event_id
            LIMIT :batchSize
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<AllocationOutboxEntity> findPendingEventsForUpdate(
            @Param("batchSize") int batchSize
    );
}
