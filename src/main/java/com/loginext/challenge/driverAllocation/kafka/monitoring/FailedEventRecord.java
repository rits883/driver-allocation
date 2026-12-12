package com.loginext.challenge.driverAllocation.kafka.monitoring;

import java.util.UUID;

public record FailedEventRecord(

        UUID failedEventId,

        UUID eventId,

        String consumerName,

        String orderReference,

        String dltTopic,

        int dltPartition,

        long dltOffset,

        String originalTopic,

        Integer originalPartition,

        Long originalOffset,

        UUID sourceRecoveryId,

        String exceptionClass,

        String exceptionMessage,

        boolean payloadValid

) {
}