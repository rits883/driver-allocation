package com.loginext.challenge.driverAllocation.kafka.recovery;
import java.util.UUID;

public record DltRecoveryCommand(UUID recoveryId,
                                 UUID eventId,
                                 String dltTopic,
                                 int dltPartition,
                                 long dltOffset,
                                 String orderReference,
                                 String payload,
                                 String requestedBy) {
}
