import os

from kafka import KafkaProducer


def main():
    topic = os.getenv("KAFKA_TOPIC", "kafka-examples")
    key = os.getenv("KAFKA_MESSAGE_KEY", "example").encode("utf-8")
    value = os.getenv("KAFKA_MESSAGE", "Hello from Python!").encode("utf-8")

    producer = KafkaProducer(
        bootstrap_servers=os.getenv("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092"),
        acks="all",
    )
    try:
        result = producer.send(topic, key=key, value=value).get(timeout=60)
        print(f"Sent to {result.topic} partition={result.partition} offset={result.offset}")
    finally:
        producer.close(timeout=5)


if __name__ == "__main__":
    main()
