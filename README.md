# Apache Kafka Producer and Consumer Examples

Small Kafka producer and consumer examples in Java, Python, and Go. They exchange UTF-8 text and can be mixed across languages.

## Start Kafka

Use an existing plaintext Kafka broker, or start one locally with [the Apache Kafka Docker image](https://kafka.apache.org/39/getting-started/docker/):

```sh
docker run --rm -d --name kafka-examples -p 127.0.0.1:9092:9092 apache/kafka:3.9.2
```

Once Kafka is ready, create the topic:

```sh
docker exec kafka-examples /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --if-not-exists --topic kafka-examples --partitions 1 --replication-factor 1
```

For an existing broker, use a topic you already have access to or create one there and set `KAFKA_TOPIC`.

## Java

With JDK 8 or newer and Maven 3.6.3 or newer, build both runnable JARs from the repository root:

```sh
mvn -f java/pom.xml package
```

Run the consumer and producer in separate terminals:

```sh
java -jar java/consumer/target/kafka-consumer.jar
java -jar java/producer/target/kafka-producer.jar
```

## Python

Create a virtual environment using Python 3.8 or newer:

```sh
python -m venv .venv
```

Activate it with `source .venv/bin/activate` on macOS/Linux, or `.\.venv\Scripts\Activate.ps1` in PowerShell. Then install the dependency:

```sh
python -m pip install -r python/requirements.txt
```

Run the consumer and producer in separate terminals with the environment activated:

```sh
python python/consumer/consumer.py
python python/producer/producer.py
```

## Go

With Go 1.23 or newer, run the consumer and producer in separate terminals:

```sh
cd go
go run ./consumer
```

```sh
cd go
go run ./producer
```

For a cross-language check, pick a producer and a consumer in different languages, such as the Go producer and the Python consumer. The producer sends one message and prints its partition and offset after Kafka acknowledges it. The consumer prints records until you press Ctrl+C.

## Configuration

Set these environment variables in each terminal that runs an example.

| Variable | Default | Used by |
| --- | --- | --- |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Both clients. Separate multiple broker addresses with commas. |
| `KAFKA_TOPIC` | `kafka-examples` | Both clients |
| `KAFKA_GROUP_ID` | `kafka-examples-java`, `kafka-examples-python`, or `kafka-examples-go` | Consumer |
| `KAFKA_MESSAGE_KEY` | `example` | Producer |
| `KAFKA_MESSAGE` | `Hello from Java!`, `Hello from Python!`, or `Hello from Go!` | Producer |

For example, set the broker in PowerShell with `$env:KAFKA_BOOTSTRAP_SERVERS = "broker.example.com:9092"` or in Bash with `export KAFKA_BOOTSTRAP_SERVERS=broker.example.com:9092`.

A new consumer group starts at the earliest available offset. An existing group resumes from its committed offsets. Set a fresh group ID to replay retained messages.

If you started the Docker container for this example, stop it with `docker stop kafka-examples`.
