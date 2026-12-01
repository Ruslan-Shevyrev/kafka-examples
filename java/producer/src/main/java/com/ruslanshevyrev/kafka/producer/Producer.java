package com.ruslanshevyrev.kafka.producer;

import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutionException;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.serialization.StringSerializer;

public class Producer {
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        Map<String, String> env = System.getenv();
        String topic = env.getOrDefault("KAFKA_TOPIC", "kafka-examples");
        String key = env.getOrDefault("KAFKA_MESSAGE_KEY", "example");
        String value = env.getOrDefault("KAFKA_MESSAGE", "Hello from Java!");

        Properties config = new Properties();
        config.setProperty(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                env.getOrDefault("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092"));
        config.setProperty(ProducerConfig.ACKS_CONFIG, "all");

        try (KafkaProducer<String, String> producer =
                new KafkaProducer<>(config, new StringSerializer(), new StringSerializer())) {
            RecordMetadata result = producer.send(new ProducerRecord<>(topic, key, value)).get();
            System.out.printf("Sent to %s partition=%d offset=%d%n",
                    result.topic(), result.partition(), result.offset());
        }
    }
}
