package com.loginext.challenge.driverAllocation.kafka.monitoring;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class AllocationOperationalMetrics {

    private final MeterRegistry meterRegistry;

    private final Counter notificationDltCounter;

    private final Counter notificationSubmittedCounter;

    private final Counter manualRetryCounter;

    public AllocationOperationalMetrics(
            MeterRegistry meterRegistry) {

        this.meterRegistry = meterRegistry;

        this.notificationDltCounter = Counter.builder(
                        "allocation.dlt.events.registered")
                .tag("consumer", "allocation-notification")
                .description("Total notification DLT events registered")
                .register(meterRegistry);

        this.notificationSubmittedCounter = Counter.builder(
                        "allocation.notification.submitted")
                .register(meterRegistry);

        this.manualRetryCounter = Counter.builder(
                        "allocation.notification.manual.retries")
                .register(meterRegistry);
    }

    public void failedEventRegistered(String consumerName) {

        meterRegistry.counter(
                "allocation.dlt.events.registered",
                "consumer",
                consumerName
        ).increment();
    }

    public void recoveryFailed(String stage) {

        meterRegistry.counter(
                "allocation.recovery.failures",
                "stage",
                stage
        ).increment();
    }

    public void notificationSubmitted() {
        notificationSubmittedCounter.increment();
    }

    public void manualRetryRequested() {
        manualRetryCounter.increment();
    }
}