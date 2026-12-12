package com.loginext.challenge.driverAllocation.kafka.recovery;

import com.loginext.challenge.driverAllocation.repository.AllocationDltRecoveryRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DltRecoveryCompletionService {

    private final AllocationDltRecoveryRepository repository;


    @Transactional
    public void markRecovered(
            UUID recoveryId,
            UUID eventId) {

        var recovery = repository
                .findByIdForUpdate(recoveryId)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Recovery not found: " + recoveryId
                        )
                );

        if (!recovery.getEventId().equals(eventId)) {

            throw new IllegalStateException(
                    "Recovery eventId mismatch"
            );
        }

        recovery.markRecovered();

        log.info(
                "Recovery processing confirmed: " +
                        "recoveryId={}, eventId={}",
                recoveryId,
                eventId
        );
    }

}
