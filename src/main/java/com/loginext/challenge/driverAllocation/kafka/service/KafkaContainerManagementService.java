package com.loginext.challenge.driverAllocation.kafka.service;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Profile("local")
@RequiredArgsConstructor
public class KafkaContainerManagementService {

private  final KafkaListenerEndpointRegistry registry;


private MessageListenerContainer getContainer(String id){

    MessageListenerContainer container = registry.getListenerContainer(id);

    if (container == null) {
        throw new IllegalArgumentException(
                "Kafka container not found: " + id
        );
    }
    return  container;

}

    public void pause(String id){
        getContainer(id).pause();
    }

    public void start(String id) {
        getContainer(id).start();
    }

    public void stop(String id) {
        getContainer(id).stop();
    }


    public Map<String, Object> status(String id) {

        MessageListenerContainer container =
                getContainer(id);

        return Map.of(
                "id", id,
                "running", container.isRunning(),
                "pauseRequested", container.isPauseRequested(),
                "consumerPaused", container.isContainerPaused()
        );
    }



}
