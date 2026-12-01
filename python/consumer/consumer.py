import os

from kafka import KafkaConsumer


def decode_text(data):
    return data.decode("utf-8", errors="replace") if data is not None else None


def main():
    topic = os.getenv("KAFKA_TOPIC", "kafka-examples")
    consumer = KafkaConsumer(
        topic,
        bootstrap_servers=os.getenv("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092"),
        group_id=os.getenv("KAFKA_GROUP_ID", "kafka-examples-python"),
        auto_offset_reset="earliest",
        enable_auto_commit=False,
        key_deserializer=decode_text,
        value_deserializer=decode_text,
    )
    try:
        while True:
            batches = consumer.poll(timeout_ms=1000)
            for records in batches.values():
                for record in records:
                    print(
                        f"{record.topic} partition={record.partition} offset={record.offset} "
                        f"key={record.key} value={record.value}",
                        flush=True,
                    )
            if batches:
                consumer.commit()
    except KeyboardInterrupt:
        pass
    finally:
        consumer.close()


if __name__ == "__main__":
    main()
