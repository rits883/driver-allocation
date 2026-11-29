package com.loginext.challenge.driverAllocation.domain.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Table(name = "allocation_audit")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AllocationAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id",
            nullable = false,
            unique = true,
            updatable = false)
    private UUID eventId;

    @Column(name = "order_reference",
            nullable = false,
            length = 100,
            updatable = false)
    private String orderReference;


    @Column(name = "event_type",
            nullable = false,
            length = 40,
            updatable = false)
    private String eventType;

    @Column(name = "payload",
            nullable = false,
            columnDefinition = "TEXT",
            updatable = false)
    private String payload;

    @Column(name = "created_at",
            nullable = false,
            updatable = false)
    private Instant createdAt;


    public AllocationAuditEntity(
            UUID eventId,
            String orderReference,
            String eventType,
            String payload) {

        this.eventId = eventId;
        this.orderReference = orderReference;
        this.eventType = eventType;
        this.payload = payload;
        this.createdAt = Instant.now();
    }




}
