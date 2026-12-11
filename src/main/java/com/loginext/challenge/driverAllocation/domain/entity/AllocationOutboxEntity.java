package com.loginext.challenge.driverAllocation.domain.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "allocation_outbox")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AllocationOutboxEntity {

    @Id
    @Column(name = "event_id", nullable = false, updatable = false)
    private UUID eventId;


    @Column(name = "order_reference", nullable = false,
            unique = true, length = 100, updatable = false)
    private String orderReference;

    @Column(name = "payload", nullable = false,
            columnDefinition = "TEXT", updatable = false)
    private String payload;

    @Column(name = "created_at", nullable = false,
            updatable = false)
    private Instant createdAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    public AllocationOutboxEntity(
            UUID eventId,
            String orderReference,
            String payload) {

        this.eventId = Objects.requireNonNull(eventId);
        this.orderReference = Objects.requireNonNull(orderReference);
        this.payload = Objects.requireNonNull(payload);
        this.createdAt = Instant.now();
    }


    public void markPublished() {

        if (this.publishedAt != null) {
            throw new IllegalStateException(
                    "Event already published: " + eventId
            );
        }

        this.publishedAt = Instant.now();
    }


    @Transient
    public boolean isPublished() {
        return publishedAt != null;
    }




}
