package com.loginext.challenge.driverAllocation.notification.exception;

import com.loginext.challenge.driverAllocation.utils.PublicationFailureType;

public class NotificationProviderException
        extends RuntimeException {

    private final PublicationFailureType failureType;

    public NotificationProviderException(
            String message,
            PublicationFailureType failureType,
            Throwable cause) {

        super(message, cause);

        this.failureType = failureType;
    }

    public PublicationFailureType getFailureType() {
        return failureType;
    }
}