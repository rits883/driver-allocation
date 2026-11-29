package com.loginext.challenge.driverAllocation.config;



import org.apache.kafka.clients.admin.NewTopic;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;

import org.springframework.context.annotation.Configuration;

import org.springframework.kafka.config.TopicBuilder;

import org.springframework.scheduling.annotation.EnableScheduling;


@Configuration
@EnableScheduling
@ConfigurationProperties(prefix = "allocation.kafka")
public class AllocationKafkaConfig {

    public static final String ALLOCATION_TOPIC = "driver-allocation-events";

    @Bean
    public NewTopic allocationEventsTopic() {
        return TopicBuilder
                .name(ALLOCATION_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

}
