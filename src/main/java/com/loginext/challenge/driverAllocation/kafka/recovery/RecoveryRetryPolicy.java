package com.loginext.challenge.driverAllocation.kafka.recovery;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class RecoveryRetryPolicy {

    private final int maxAttempts;
    private final long initialBackoffMs;
    private final long maxBackoffMs;

    public RecoveryRetryPolicy(
            @Value("${allocation.kafka.recovery-max-attempts:5}")
            int maxAttempts,

            @Value("${allocation.kafka.recovery-initial-backoff-ms:5000}")
            long initialBackoffMs,

            @Value("${allocation.kafka.recovery-max-backoff-ms:60000}")
            long maxBackoffMs) {

        if (maxAttempts < 1
                || initialBackoffMs < 1
                || maxBackoffMs < initialBackoffMs) {

            throw new IllegalArgumentException(
                    "Invalid recovery retry configuration"
            );
        }

        this.maxAttempts = maxAttempts;
        this.initialBackoffMs = initialBackoffMs;
        this.maxBackoffMs = maxBackoffMs;
    }

    public boolean isExhausted(int attempts) {

        return attempts >= maxAttempts;
    }

    public Duration calculateBackoff(int attempts) {

        if (attempts < 1) {
            throw new IllegalArgumentException(
                    "Attempts must be positive"
            );
        }

        long delay = initialBackoffMs;

        for (int i = 1; i < attempts; i++) {

            if (delay >= maxBackoffMs) {
                break;
            }

            if (delay > maxBackoffMs / 2) {
                delay = maxBackoffMs;
                break;
            }

            delay *= 2;
        }

        return Duration.ofMillis(delay);
    }
}