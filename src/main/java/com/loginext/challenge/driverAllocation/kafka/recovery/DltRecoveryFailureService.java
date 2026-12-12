package com.loginext.challenge.driverAllocation.kafka.recovery;

import com.loginext.challenge.driverAllocation.repository.AllocationDltRecoveryRepository;
import com.loginext.challenge.driverAllocation.utils.RecoveryFailureStage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DltRecoveryFailureService {

    private final AllocationDltRecoveryRepository repository;

    @Transactional(propagation = Propagation.MANDATORY)
    public void markConsumerFailed(
            UUID recoveryId,
            UUID eventId,
            String error) {

        var recovery = repository
                .findByIdForUpdate(recoveryId)
                .orElse(null);

        if (recovery == null) {

            log.error(
                    "Recovery not found: recoveryId={}",
                    recoveryId
            );

            return;
        }

        if (!recovery.getEventId().equals(eventId)) {

            log.error(
                    "Recovery event mismatch: recoveryId={}, eventId={}",
                    recoveryId,
                    eventId
            );

            return;
        }

        recovery.markFailed(
                RecoveryFailureStage.CONSUMER_PROCESSING,
                error
        );
    }
}