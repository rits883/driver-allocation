package com.loginext.challenge.driverAllocation.kafka.monitoring;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FailedEventQueryService {

    private final FailedEventRegistryReader reader;

    private static final Set<String> VALID_STATUSES = Set.of("NOT_REQUESTED", "PENDING", "PUBLISHED", "RECOVERED", "FAILED");


    @Transactional(readOnly = true)
    public FailedEventPage search(String orderReference, String recoveryStatus, int page, int size) {

        if (page < 0 || size < 1 || size > 100) {

            throw new IllegalArgumentException("Invalid pagination parameters");
        }

        if (recoveryStatus != null && !VALID_STATUSES.contains(recoveryStatus)) {

            throw new IllegalArgumentException("Invalid recovery status");
        }

        return reader.search(orderReference, recoveryStatus, page, size);
    }


    @Transactional(readOnly = true)
    public Optional<FailedEventResponse> findById(UUID failedEventId) {

        return reader.findById(failedEventId);
    }
}