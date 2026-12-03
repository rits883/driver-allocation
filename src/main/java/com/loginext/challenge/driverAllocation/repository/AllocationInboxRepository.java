package com.loginext.challenge.driverAllocation.repository;

import com.loginext.challenge.driverAllocation.domain.entity.AllocationInboxEntity;
import com.loginext.challenge.driverAllocation.domain.entity.AllocationInboxId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
@Repository
public interface AllocationInboxRepository extends JpaRepository<AllocationInboxEntity,
        AllocationInboxId> {


    @Modifying
    @Transactional(propagation = Propagation.MANDATORY)
    @Query(value = """
            INSERT INTO allocation_inbox (
                consumer_name,
                event_id
            )
            VALUES (
                :consumerName,
                :eventId
            )
            ON CONFLICT (consumer_name, event_id)
            DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("consumerName") String consumerName,
            @Param("eventId") UUID eventId
    );

}
