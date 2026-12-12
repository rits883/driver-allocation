package com.loginext.challenge.driverAllocation.kafka.monitoring;

import com.loginext.challenge.driverAllocation.kafka.recovery.DltRecoveryFailureService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FailedEventMonitoringService {

    private final FailedEventRegistryWriter registryWriter;

    private final DltRecoveryFailureService recoveryFailureService;

    private final AllocationOperationalMetrics metrics;

    private final CommittedMetricRecorder metricRecorder;

    @Transactional
    public void register(FailedEventRecord record) {

        int inserted =
                registryWriter.insertIfAbsent(record);

        if (inserted == 0) {

            log.info(
                    "Duplicate DLT observation ignored: " +
                            "topic={}, partition={}, offset={}",
                    record.dltTopic(),
                    record.dltPartition(),
                    record.dltOffset()
            );

            return;
        }

        if (record.sourceRecoveryId() != null
                && record.eventId() != null) {

            recoveryFailureService.markConsumerFailed(
                    record.sourceRecoveryId(),
                    record.eventId(),
                    record.exceptionMessage()
            );
        }

        log.warn(
                "Failed event registered: " +
                        "failedEventId={}, eventId={}, " +
                        "topic={}, partition={}, offset={}",
                record.failedEventId(),
                record.eventId(),
                record.dltTopic(),
                record.dltPartition(),
                record.dltOffset()
        );

        metricRecorder.afterCommit(
                () -> metrics.failedEventRegistered(
                        record.consumerName()
                )
        );
    }
}