package com.loginext.challenge.driverAllocation.kafka.config;


import org.apache.kafka.clients.admin.NewTopic;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

import org.springframework.context.annotation.Configuration;

import org.springframework.kafka.annotation.EnableKafkaRetryTopic;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;

import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.util.backoff.FixedBackOff;


@Configuration
@EnableScheduling
@EnableKafkaRetryTopic
@ConditionalOnProperty(prefix = "allocation.kafka", name = "enabled", havingValue = "true")
public class AllocationKafkaConfig {

    public static final String ALLOCATION_TOPIC = "driver-allocation-events";
    public static final String ALLOCATION_AUDIT_DLT =

            "driver-allocation-events.audit.DLT";
    public static final String ALLOCATION_NOTIFICATION_DLT = ALLOCATION_TOPIC + ".notification.DLT";

    private int partitions = 3;

    private int replicationFactor = 1;

    @Bean
    public NewTopic allocationEventsTopic() {
        return TopicBuilder.name(ALLOCATION_TOPIC).partitions(partitions).replicas(replicationFactor).build();
    }

    @Bean
    public NewTopic allocationAuditDltTopic() {

        return TopicBuilder.name(ALLOCATION_AUDIT_DLT).partitions(partitions).replicas(replicationFactor).build();
    }


    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, String> dltMonitoringContainerFactory(ConsumerFactory<String, String> consumerFactory) {

        var factory = new ConcurrentKafkaListenerContainerFactory<String, String>();

        factory.setConsumerFactory(consumerFactory);

        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.RECORD);

        factory.setCommonErrorHandler(new DefaultErrorHandler(new FixedBackOff(5000L, FixedBackOff.UNLIMITED_ATTEMPTS)));

        return factory;
    }

}
