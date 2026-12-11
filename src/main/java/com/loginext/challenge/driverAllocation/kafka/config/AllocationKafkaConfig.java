package com.loginext.challenge.driverAllocation.kafka.config;



import org.apache.kafka.clients.admin.NewTopic;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

import org.springframework.context.annotation.Configuration;

import org.springframework.kafka.annotation.EnableKafkaRetryTopic;
import org.springframework.kafka.config.TopicBuilder;

import org.springframework.scheduling.annotation.EnableScheduling;


@Configuration
@EnableScheduling
@EnableKafkaRetryTopic
@ConditionalOnProperty(
        prefix = "allocation.kafka",
        name = "enabled",
        havingValue = "true"
)
public class AllocationKafkaConfig {

    public static final String ALLOCATION_TOPIC = "driver-allocation-events";
    public static final String ALLOCATION_AUDIT_DLT =
            "driver-allocation-events.audit.DLT";
    private int partitions = 3;

    private int replicationFactor = 1;

    @Bean
    public NewTopic allocationEventsTopic() {
        return TopicBuilder
                .name(ALLOCATION_TOPIC)
                .partitions(partitions)
                .replicas(replicationFactor)
                .build();
    }

    @Bean
    public NewTopic allocationAuditDltTopic() {

        return TopicBuilder
                .name(ALLOCATION_AUDIT_DLT)
                .partitions(partitions)
                .replicas(replicationFactor)
                .build();
    }

}
