package com.ruslanshevyrev.kafka.consumer;

import java.time.Duration;
import java.util.Collections;
import java.util.Map;
import java.util.Properties;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.errors.WakeupException;
import org.apache.kafka.common.serialization.StringDeserializer;

public class Consumer {
    public static void main(String[] args) {
        Map<String, String> env = System.getenv();
        String topic = env.getOrDefault("KAFKA_TOPIC", "kafka-examples");

        Properties config = new Properties();
        config.setProperty(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                env.getOrDefault("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092"));
        config.setProperty(ConsumerConfig.GROUP_ID_CONFIG,
                env.getOrDefault("KAFKA_GROUP_ID", "kafka-examples-java"));
        config.setProperty(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        config.setProperty(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");

        Thread mainThread = Thread.currentThread();
        try (KafkaConsumer<String, String> consumer =
                new KafkaConsumer<>(config, new StringDeserializer(), new StringDeserializer())) {
            Thread shutdownHook = new Thread(() -> {
                consumer.wakeup();
                try {
                    mainThread.join();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            Runtime.getRuntime().addShutdownHook(shutdownHook);
            try {
                consumer.subscribe(Collections.singletonList(topic));
                while (true) {
                    ConsumerRecords<String, String> records = consumer.poll(Duration.ofSeconds(1));
                    for (ConsumerRecord<String, String> record : records) {
                        System.out.printf("%s partition=%d offset=%d key=%s value=%s%n",
                                record.topic(), record.partition(), record.offset(), record.key(), record.value());
                    }
                    if (!records.isEmpty()) {
                        consumer.commitSync();
                    }
                }
            } catch (WakeupException e) {
                if (!shutdownHook.isAlive()) {
                    throw e;
                }
            }
        }
    }
}
