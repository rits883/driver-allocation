package com.loginext.challenge.driverAllocation.kafka.recovery;

import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.TopicPartition;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Properties;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DltRecordReader {

    private static final Duration READ_TIMEOUT =
            Duration.ofSeconds(5);

    private static final Duration POLL_INTERVAL =
            Duration.ofMillis(250);

    private final ConsumerFactory<Object, Object> consumerFactory;

    public ConsumerRecord<Object, Object> read(
            String topic,
            int partition,
            long offset) {

        if (partition < 0 || offset < 0) {
            throw new IllegalArgumentException(
                    "Partition and offset must be non-negative"
            );
        }

        Properties properties = new Properties();

        properties.setProperty(
                ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG,
                "false"
        );

        properties.setProperty(
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,
                "none"
        );

        TopicPartition topicPartition =
                new TopicPartition(topic, partition);

        try (var consumer = consumerFactory.createConsumer(
                "dlt-recovery-reader",
                "dlt-reader",
                "-" + UUID.randomUUID(),
                properties
        )) {

            consumer.assign(List.of(topicPartition));

            consumer.seek(topicPartition, offset);

            long startTime = System.nanoTime();

            while (System.nanoTime() - startTime
                    < READ_TIMEOUT.toNanos()) {

                var records = consumer.poll(POLL_INTERVAL);

                var match = records.records(topicPartition)
                        .stream()
                        .filter(record -> record.offset() >= offset)
                        .findFirst();

                if (match.isPresent()) {

                    var record = match.get();

                    if (record.offset() != offset) {

                        throw new IllegalStateException(
                                "Requested DLT record is unavailable. "
                                        + "Expected offset: " + offset
                                        + ", Found offset: " + record.offset()
                        );
                    }

                    return record;
                }
            }

            throw new IllegalStateException(
                    "DLT record not found within polling deadline. "
                            + "Topic: " + topic
                            + ", Partition: " + partition
                            + ", Offset: " + offset
            );
        }
    }
}