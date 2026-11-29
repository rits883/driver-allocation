package com.loginext.challenge.driverAllocation.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Getter
@Table(name = "allocation_inbox")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AllocationInboxEntity {

    @EmbeddedId
    private AllocationInboxId id;

    @Column(name = "processed_at",
            nullable = false,
            updatable = false)
    private Instant processedAt;

}
