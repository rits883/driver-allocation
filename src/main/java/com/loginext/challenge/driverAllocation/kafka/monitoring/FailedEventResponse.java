package com.loginext.challenge.driverAllocation.kafka.monitoring;

import java.time.Instant;
import java.util.UUID;

public record FailedEventResponse(

        UUID failedEventId,

        UUID eventId,

        String orderReference,

        String consumerName,

        String dltTopic,

        int dltPartition,

        long dltOffset,

        String exceptionClass,

        String exceptionMessage,

        boolean payloadValid,

        Instant detectedAt,

        UUID recoveryId,

        String recoveryStatus,

        String failureStage

) {
}