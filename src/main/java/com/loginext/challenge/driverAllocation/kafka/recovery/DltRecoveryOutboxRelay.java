package com.loginext.challenge.driverAllocation.kafka.recovery;

import com.loginext.challenge.driverAllocation.domain.entity.AllocationDltRecoveryEntity;
import com.loginext.challenge.driverAllocation.kafka.config.AllocationKafkaConfig;
import com.loginext.challenge.driverAllocation.repository.AllocationDltRecoveryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "allocation.kafka",
        name = "enabled",
        havingValue = "true"

)
public class DltRecoveryOutboxRelay {

    private final AllocationDltRecoveryRepository repository;

    private final KafkaTemplate<String, String> kafkaTemplate;

    private final RecoveryRetryPolicy retryPolicy;


    @Scheduled(
            fixedDelayString = "${allocation.kafka.recovery-poll-ms:1000}"
    )
    @Transactional
    public void publishPendingRecoveries() {

        List<AllocationDltRecoveryEntity> recoveries = repository.findPendingForUpdate(1);

        if (recoveries.isEmpty()) {
            return;
        }
        AllocationDltRecoveryEntity recovery = recoveries.get(0);

        recovery.incrementPublicationAttempts();

        try {

            var result = kafkaTemplate.send(AllocationKafkaConfig.ALLOCATION_TOPIC, recovery.getOrderReference(), recovery.getPayload()).get(15, TimeUnit.SECONDS);

            recovery.markPublished();

            log.info(
                    "Recovery acknowledged: recoveryId={}, " +
                            "eventId={}, partition={}, offset={}",
                    recovery.getRecoveryId(),
                    recovery.getEventId(),
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset()
            );

        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Recovery publication interrupted",
                    ex
            );
        } catch (ExecutionException | TimeoutException ex) {

            handlePublicationFailure(recovery, ex);

            throw new IllegalStateException(
                    "Recovery publication failed: "
                            + recovery.getRecoveryId(),
                    ex
            );
        }

    }


    private void handlePublicationFailure(
            AllocationDltRecoveryEntity recovery,
            Throwable exception) {

        String error =
                exception.getClass().getSimpleName()
                        + ": "
                        + exception.getMessage();

        int attempts = recovery.getPublicationAttempts();

        if (retryPolicy.isExhausted(attempts)) {

            recovery.markFailed(error);

            log.error(
                    "Recovery retries exhausted: " +
                            "recoveryId={}, attempts={}",
                    recovery.getRecoveryId(),
                    attempts,
                    exception
            );

            return;
        }

        Duration backoff =
                retryPolicy.calculateBackoff(attempts);

        Instant nextRetryAt =
                Instant.now().plus(backoff);

        recovery.recordPublicationFailure(
                error,
                nextRetryAt
        );

        log.warn(
                "Recovery retry scheduled: " +
                        "recoveryId={}, attempts={}, nextRetryAt={}",
                recovery.getRecoveryId(),
                attempts,
                nextRetryAt
        );
    }



}
