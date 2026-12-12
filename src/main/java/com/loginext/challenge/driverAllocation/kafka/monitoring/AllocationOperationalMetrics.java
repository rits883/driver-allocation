package com.loginext.challenge.driverAllocation.kafka.monitoring;

import io.micrometer.core.instrument.MeterRegistry;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AllocationOperationalMetrics {

    private final MeterRegistry meterRegistry;


    public void failedEventRegistered(
            String consumerName) {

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

        meterRegistry.counter(
                "allocation.notification.submitted"
        ).increment();
    }


    public void manualRetryRequested() {

        meterRegistry.counter(
                "allocation.notification.manual.retries"
        ).increment();
    }
}