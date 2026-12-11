package com.loginext.challenge.driverAllocation.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Getter
@Embeddable
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AllocationInboxId implements Serializable {

    @Column(name = "consumer_name",
            nullable = false,
            length = 100,
            updatable = false)
    private String consumerName;


    @Column(name = "event_id",
            nullable = false,
            updatable = false)
    private UUID eventId;

    public AllocationInboxId(
            String consumerName,
            UUID eventId) {

        this.consumerName =
                Objects.requireNonNull(consumerName);

        this.eventId =
                Objects.requireNonNull(eventId);
    }

}
