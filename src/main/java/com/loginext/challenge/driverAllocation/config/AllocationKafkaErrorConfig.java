package com.loginext.challenge.driverAllocation.config;

import com.loginext.challenge.driverAllocation.exception.InvalidAllocationEventException;
import com.loginext.challenge.driverAllocation.kafka.config.AllocationKafkaConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.TopicPartition;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.kafka.autoconfigure.ConcurrentKafkaListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Slf4j
@Configuration
public class AllocationKafkaErrorConfig {


    @Bean
    public DeadLetterPublishingRecoverer allocationAuditRecoverer(
            KafkaTemplate<String, String> kafkaTemplate) {

        DeadLetterPublishingRecoverer recoverer =
                new DeadLetterPublishingRecoverer(
                        kafkaTemplate,
                        (record, exception) ->
                                new TopicPartition(
                                        AllocationKafkaConfig.ALLOCATION_AUDIT_DLT,
                                        record.partition()
                                )
                );

        recoverer.setFailIfSendResultIsError(true);

        return recoverer;
    }



    @Bean
    public ConcurrentKafkaListenerContainerFactory<Object,Object>
        allocationAuditKafkaListenerContainerFactory(ConsumerFactory<Object, Object> consumerFactory,
                                                     ConcurrentKafkaListenerContainerFactoryConfigurer configurer,
                                                     @Qualifier("allocationAuditRecoverer")
                                                     DeadLetterPublishingRecoverer recoverer){

        var factory =
                new ConcurrentKafkaListenerContainerFactory<Object, Object>();

        configurer.configure(factory, consumerFactory);

        factory.setCommonErrorHandler(
                createAuditErrorHandler(recoverer)
        );

        return factory;


    }


    private DefaultErrorHandler createAuditErrorHandler(DeadLetterPublishingRecoverer recoverer){

        FixedBackOff backOff = new FixedBackOff(2000L,2L);

        DefaultErrorHandler errorHandler = new DefaultErrorHandler(recoverer,backOff);

        errorHandler.addNotRetryableExceptions(InvalidAllocationEventException.class);

        errorHandler.setRetryListeners((record, exception, deliveryAttempt) ->{
            log.warn(
                    "Audit processing failed: " +
                            "topic={}, partition={}, offset={}, attempt={}",
                    record.topic(),
                    record.partition(),
                    record.offset(),
                    deliveryAttempt
            );
        } );
        return  errorHandler;
    }

}
