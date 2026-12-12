package com.loginext.challenge.driverAllocation.notification.provider;

import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class SimulatedNotificationProvider
        implements NotificationProvider {

    private final Map<String, NotificationResult>
            submittedNotifications =
            new ConcurrentHashMap<>();

    @Override
    public NotificationResult send(
            NotificationRequest request) {

        return submittedNotifications.computeIfAbsent(
                request.idempotencyKey(),
                key -> {

                    String providerMessageId =
                            UUID.randomUUID().toString();

                    log.info(
                            "Simulating notification submission: " +
                                    "eventId={}, order={}, channel={}, " +
                                    "providerMessageId={}",
                            request.eventId(),
                            request.orderReference(),
                            request.channel(),
                            providerMessageId
                    );

                    return new NotificationResult(
                            providerMessageId
                    );
                }
        );
    }
}