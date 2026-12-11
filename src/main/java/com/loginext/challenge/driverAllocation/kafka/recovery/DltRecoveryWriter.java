package com.loginext.challenge.driverAllocation.kafka.recovery;

import com.loginext.challenge.driverAllocation.repository.AllocationDltRecoveryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DltRecoveryWriter {

    private final AllocationDltRecoveryRepository repository;


    @Transactional
    public UUID enqueue(DltRecoveryCommand command) {

        int inserted = repository.insertIfAbsent(
                command.recoveryId(),
                command.eventId(),
                command.dltTopic(),
                command.dltPartition(),
                command.dltOffset(),
                command.orderReference(),
                command.payload(),
                command.requestedBy()
        );

        if (inserted == 0) {
            throw new IllegalStateException(
                    "Recovery already requested"
            );
        }

        return command.recoveryId();

    }


}
