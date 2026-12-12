package com.loginext.challenge.driverAllocation.notification.recovery;

import com.loginext.challenge.driverAllocation.domain.entity.AllocationNotificationOutboxEntity;
import com.loginext.challenge.driverAllocation.repository.AllocationDltRecoveryRepository;
import com.loginext.challenge.driverAllocation.utils.NotificationStatus;

import com.loginext.challenge.driverAllocation.utils.RecoveryFailureStage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationRecoveryService {

    private final AllocationDltRecoveryRepository
            recoveryRepository;


    @Transactional(propagation = Propagation.MANDATORY)
    public void associate(
            UUID recoveryId,
            AllocationNotificationOutboxEntity notification) {

        var recovery = recoveryRepository
                .findByIdForUpdate(recoveryId)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Recovery not found: " + recoveryId
                        )
                );

        if (!recovery.getEventId()
                .equals(notification.getEventId())) {

            throw new IllegalStateException(
                    "Recovery eventId mismatch"
            );
        }

        recovery.associateNotification(
                notification.getNotificationId()
        );

        if (notification.getStatus()
                == NotificationStatus.SUBMITTED) {

            recovery.markRecovered();

        } else if (notification.getStatus()
                == NotificationStatus.FAILED) {

            recovery.markFailed(
                    RecoveryFailureStage.NOTIFICATION_SUBMISSION,
                    notification.getLastError()
            );
        }

        log.info(
                "Recovery associated: recoveryId={}, notificationId={}",
                recoveryId,
                notification.getNotificationId()
        );
    }


    @Transactional(propagation = Propagation.MANDATORY)
    public void completeRecoveries(
            AllocationNotificationOutboxEntity notification) {

        if (notification.getStatus()
                != NotificationStatus.SUBMITTED) {

            throw new IllegalStateException(
                    "Notification has not been submitted"
            );
        }

        var recoveries =
                recoveryRepository.findByNotificationIdForUpdate(
                        notification.getNotificationId()
                );

        for (var recovery : recoveries) {

            if (!recovery.getEventId()
                    .equals(notification.getEventId())) {

                throw new IllegalStateException(
                        "Recovery eventId mismatch"
                );
            }

            recovery.markRecovered();
        }

        log.info(
                "Notification recoveries completed: " +
                        "notificationId={}, recoveryCount={}",
                notification.getNotificationId(),
                recoveries.size()
        );
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void failRecoveries(
            AllocationNotificationOutboxEntity notification,
            String error) {

        if (notification.getStatus()
                != NotificationStatus.FAILED) {

            throw new IllegalStateException(
                    "Notification is not failed"
            );
        }

        var recoveries =
                recoveryRepository.findByNotificationIdForUpdate(
                        notification.getNotificationId()
                );

        for (var recovery : recoveries) {

            if (!recovery.getEventId()
                    .equals(notification.getEventId())) {

                throw new IllegalStateException(
                        "Recovery eventId mismatch"
                );
            }

            recovery.markFailed(
                    RecoveryFailureStage.NOTIFICATION_SUBMISSION,
                    error
            );
        }

        log.warn(
                "Associated notification recoveries evaluated: " +
                        "notificationId={}, recoveryCount={}",
                notification.getNotificationId(),
                recoveries.size()
        );
    }
}