# Apache Kafka Producer and Consumer Examples

[Читать на русском](README.ru.md)

Kafka producer and consumer examples in Java, Python, and Go. All three implementations exchange UTF-8 text using the same topic and configuration variables, so any producer can send to any consumer.

## Start Kafka

Use an existing Kafka broker with a `PLAINTEXT` listener, or start a local broker with Docker.

```sh
docker run --rm -d --name kafka-examples -p 127.0.0.1:9092:9092 apache/kafka:3.9.2
```

Once the broker is ready, create the example topic.

```sh
docker exec kafka-examples /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --if-not-exists --topic kafka-examples --partitions 1 --replication-factor 1
```

With an existing broker, set `KAFKA_BOOTSTRAP_SERVERS` to its address and `KAFKA_TOPIC` to a topic you can read and write. To stop the local container when finished, run `docker stop kafka-examples`.

## Java

Use JDK 8 or newer and Maven 3.6.3 or newer. The build targets Java 8 and has been verified on JDK 25. On Windows, run `mvn -v` to check which JDK Maven is using.

From the repository root, build both runnable JARs.

```sh
mvn -f java/pom.xml package
```

Run the [consumer](java/consumer/src/main/java/com/ruslanshevyrev/kafka/consumer/Consumer.java) and [producer](java/producer/src/main/java/com/ruslanshevyrev/kafka/producer/Producer.java) in separate terminals.

```sh
java -jar java/consumer/target/kafka-consumer.jar
```
```sh
java -jar java/producer/target/kafka-producer.jar
```

In VS Code, open the repository root with the **Extension Pack for Java** installed and wait for Maven import. Open `Consumer.java` or `Producer.java` and select **Run** or **Debug** above `main`. If the IDE still picks up an entry point from a deleted project, run **Java: Clean Java Language Server Workspace** from the Command Palette.

## Python

Use Python 3.8 or newer. From the repository root, create a virtual environment.

```sh
python -m venv .venv
```

Activate it in each terminal with `.\.venv\Scripts\Activate.ps1` in PowerShell or `source .venv/bin/activate` in Bash. Install the dependency once.

```sh
python -m pip install -r python/requirements.txt
```

Run the [consumer](python/consumer/consumer.py) and [producer](python/producer/producer.py) in separate terminals.

```sh
python python/consumer/consumer.py
```
```sh
python python/producer/producer.py
```

## Go

Use Go 1.23 or newer. The module lives in [`go/`](go/go.mod), with dependencies recorded in `go.mod` and `go.sum`. From the repository root, use separate terminals for the [consumer](go/consumer/main.go) and [producer](go/producer/main.go).

```sh
cd go
go run ./consumer
```
```sh
cd go
go run ./producer
```

To check the build, run `go build ./...` from `go/`. In VS Code with the Go extension installed, open the relevant `main.go` and use **F5** to debug or **Ctrl+F5** to run. Choose **Go** if prompted for a debugger and install **Delve** if prompted.

## Configuration

Set environment variables in each terminal before starting an example. All examples use the defaults below when the variables are unset.

| Variable | Default | Purpose |
| --- | --- | --- |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Broker addresses separated by commas |
| `KAFKA_TOPIC` | `kafka-examples` | Topic for producing and consuming |
| `KAFKA_GROUP_ID` | `kafka-examples-java`, `kafka-examples-python`, or `kafka-examples-go` | Consumer group |
| `KAFKA_MESSAGE_KEY` | `example` | Message key |
| `KAFKA_MESSAGE` | `Hello from Java!`, `Hello from Python!`, or `Hello from Go!` | Message text |

For example, set a custom topic with `$env:KAFKA_TOPIC = "my-topic"` in PowerShell or `export KAFKA_TOPIC=my-topic` in Bash. To pass terminal variables to a VS Code debug session, launch VS Code from that environment or set them in the launch configuration. The examples read the process environment and do not load `.env` automatically.

## Check message delivery

Start a consumer and then a producer. For a cross-language check, use the Python consumer with the Go producer, or mix any other pair. The producer sends one message and prints its partition and offset after Kafka acknowledges it. The consumer prints the key and value, commits the offset after processing, and waits for more messages until you press **Ctrl+C**.

A new consumer group reads from the earliest available offset. An existing group resumes at its committed offsets. Use a fresh `KAFKA_GROUP_ID` to replay retained messages.

<table>
	<tr>
		<td valign="center" width="49%"><img src="https://github.com/Ruslan-Shevyrev/Ruslan-Shevyrev/blob/main/logoRS/logo_mini.gif" title="logo"></td>
		<td valign="center" width="49%"><img src="https://github.com/Ruslan-Shevyrev/Ruslan-Shevyrev/blob/main/logoRS/logoRS_FULL.png" title="RuslanShevyrev"></td>
	</tr>
</table>
