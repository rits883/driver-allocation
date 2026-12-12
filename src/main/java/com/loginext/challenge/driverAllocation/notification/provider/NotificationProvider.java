package com.loginext.challenge.driverAllocation.notification.provider;

public interface NotificationProvider {

    NotificationResult send(
            NotificationRequest request
    );

}
