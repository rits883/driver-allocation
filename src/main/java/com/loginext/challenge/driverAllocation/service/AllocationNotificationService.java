package com.loginext.challenge.driverAllocation.service;

import com.loginext.challenge.driverAllocation.kafka.events.AllocationOutcomeEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AllocationNotificationService {

    public static  final  String CONSUMER_NAME ="allocation-notification";


    public void process(AllocationOutcomeEvent event){
        log.info("::CALLED process::");
        if (!"DRIVER_ALLOCATED".equals(event.eventType())){
            log.info("Notification not required for order={}",
                    event.orderReference());
            return;
        }

        log.info("Simulating notification: eventId={}, order={}, driverId={}",
                event.eventId(),event.orderReference(),event.driverId());
    }




}
