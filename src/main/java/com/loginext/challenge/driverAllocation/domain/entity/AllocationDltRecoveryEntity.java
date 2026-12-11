package com.loginext.challenge.driverAllocation.domain.entity;

import com.loginext.challenge.driverAllocation.utils.DltRecoveryStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor
@Table(name = "allocation_dlt_recovery",
uniqueConstraints =
@UniqueConstraint(name = "uk_dlt_recovery_record",
columnNames = {
        "dlt_topic",
        "dlt_partition",
        "dlt_offset"
}))
public class AllocationDltRecoveryEntity {


    @Id
    @Column(name = "recovery_id", updatable = false)
    private UUID recoveryId;

    @Column(name = "event_id", nullable = false)
    private UUID eventId;


    @Column(name = "dlt_topic", nullable = false, length = 249)
    private String dltTopic;


    @Column(name = "dlt_partition", nullable = false)
    private int dltPartition;

    @Column(name = "dlt_offset", nullable = false)
    private long dltOffset;


    @Column(name = "order_reference", nullable = false, length = 100)
    private String orderReference;

    @Column(name = "payload", nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private DltRecoveryStatus status;

    @Column(name = "publication_attempts", nullable = false)
    private int publicationAttempts;

    @Column(name = "requested_by", nullable = false, length = 100)
    private String requestedBy;

    @Column(name = "requested_at", nullable = false)
    private Instant requestedAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "recovered_at")
    private Instant recoveredAt;

    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;



    public void markPublished() {

        if (status != DltRecoveryStatus.PENDING) {
            throw new IllegalStateException(
                    "Recovery is not pending"
            );
        }

        this.status = DltRecoveryStatus.PUBLISHED;
        this.publishedAt = Instant.now();
        this.lastError = null;
    }

    public void incrementPublicationAttempts() {
        this.publicationAttempts++;
    }





}
