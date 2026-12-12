package com.loginext.challenge.driverAllocation.kafka.recovery;

import com.loginext.challenge.driverAllocation.domain.entity.AllocationDltRecoveryEntity;
import com.loginext.challenge.driverAllocation.kafka.config.AllocationKafkaConfig;
import com.loginext.challenge.driverAllocation.kafka.config.AllocationKafkaHeaders;
import com.loginext.challenge.driverAllocation.repository.AllocationDltRecoveryRepository;
import com.loginext.challenge.driverAllocation.utils.PublicationFailureType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.apache.kafka.common.KafkaException;
import org.springframework.kafka.support.SendResult;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "allocation.kafka", name = "enabled", havingValue = "true"

)
public class DltRecoveryOutboxRelay {

    private final AllocationDltRecoveryRepository repository;

    private final KafkaTemplate<String, String> kafkaTemplate;

    private final RecoveryRetryPolicy retryPolicy;

    private final KafkaPublicationFailureClassifier failureClassifier;


    @Scheduled(fixedDelayString = "${allocation.kafka.recovery-poll-ms:1000}")
    @Transactional
    public void publishPendingRecoveries() {

        List<AllocationDltRecoveryEntity> recoveries = repository.findPendingForUpdate(1);

        if (recoveries.isEmpty()) {
            return;
        }

        AllocationDltRecoveryEntity recovery = recoveries.get(0);

        recovery.incrementPublicationAttempts();

        SendResult<String, String> result;

        try {

            ProducerRecord<String, String> record = new ProducerRecord<>(AllocationKafkaConfig.ALLOCATION_TOPIC, recovery.getOrderReference(), recovery.getPayload());

            record.headers().add(AllocationKafkaHeaders.RECOVERY_ID, recovery.getRecoveryId().toString().getBytes(StandardCharsets.UTF_8));

            result = kafkaTemplate.send(record).get(15, TimeUnit.SECONDS);


        } catch (InterruptedException ex) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException("Recovery publication interrupted", ex);

        } catch (ExecutionException | TimeoutException | KafkaException | org.springframework.kafka.KafkaException ex) {

            handlePublicationFailure(recovery, ex);

            return;
        }

        recovery.markPublished();

        log.info("Recovery acknowledged: recoveryId={}, " + "eventId={}, partition={}, offset={}", recovery.getRecoveryId(), recovery.getEventId(), result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
    }


    private void handlePublicationFailure(AllocationDltRecoveryEntity recovery, Throwable exception) {

        PublicationFailureType failureType = failureClassifier.classify(exception);

        String error = failureType + ": " + exception.getMessage();

        int attempts = recovery.getPublicationAttempts();

        if (failureType == PublicationFailureType.UNKNOWN) {

            throw new IllegalStateException("Unclassified publication failure", exception);
        }

        if (failureType == PublicationFailureType.NON_RETRIABLE || retryPolicy.isExhausted(attempts)) {

            recovery.markFailed(error);


            log.error("Recovery publication stopped: " + "recoveryId={}, attempts={}, failureType={}", recovery.getRecoveryId(), attempts, failureType, exception);

            return;
        }

        Duration backoff = retryPolicy.calculateBackoff(attempts);

        Instant nextRetryAt = Instant.now().plus(backoff);

        recovery.recordPublicationFailure(error, nextRetryAt);

        log.warn("Recovery retry scheduled: " + "recoveryId={}, attempts={}, " + "failureType={}, nextRetryAt={}", recovery.getRecoveryId(), attempts, failureType, nextRetryAt);
    }


}
