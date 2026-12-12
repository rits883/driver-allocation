package com.loginext.challenge.driverAllocation.kafka.monitoring;

import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class FailedEventRegistryWriter {

    private final JdbcTemplate jdbcTemplate;

    @Transactional(propagation = Propagation.MANDATORY)
    public int insertIfAbsent(FailedEventRecord record) {

        return jdbcTemplate.update("""
                INSERT INTO allocation_failed_event_registry (
                    failed_event_id,
                    event_id,
                    consumer_name,
                    order_reference,
                    dlt_topic,
                    dlt_partition,
                    dlt_offset,
                    original_topic,
                    original_partition,
                    original_offset,
                    source_recovery_id,
                    exception_class,
                    exception_message,
                    payload_valid
                )
                VALUES (
                    ?, ?, ?, ?, ?, ?, ?,
                    ?, ?, ?, ?, ?, ?, ?
                )
                ON CONFLICT (
                    dlt_topic,
                    dlt_partition,
                    dlt_offset
                )
                DO NOTHING
                """,

                record.failedEventId(),
                record.eventId(),
                record.consumerName(),
                record.orderReference(),
                record.dltTopic(),
                record.dltPartition(),
                record.dltOffset(),
                record.originalTopic(),
                record.originalPartition(),
                record.originalOffset(),
                record.sourceRecoveryId(),
                record.exceptionClass(),
                record.exceptionMessage(),
                record.payloadValid()
        );
    }
}