package com.loginext.challenge.driverAllocation.notification.provider;

import java.util.UUID;

public record NotificationRequest(UUID notificationId,

                                  UUID eventId,

                                  String orderReference,

                                  String channel,

                                  String idempotencyKey,

                                  String payload) {
}
