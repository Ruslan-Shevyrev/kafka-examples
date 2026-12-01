# Apache Kafka Producer and Consumer Examples

[Read in English](README.md)

Примеры producer и consumer для Kafka на Java, Python и Go. Все три реализации обмениваются текстом в UTF-8 и используют общий топик и переменные окружения. Можно отправлять сообщения на одном языке и читать их на другом.

## Запуск Kafka

Используйте существующий брокер с подключением по `PLAINTEXT` или запустите локальный брокер через Docker.

```sh
docker run --rm -d --name kafka-examples -p 127.0.0.1:9092:9092 apache/kafka:3.9.2
```

Когда брокер запустится, создайте топик для примеров.

```sh
docker exec kafka-examples /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --if-not-exists --topic kafka-examples --partitions 1 --replication-factor 1
```

Для существующего брокера задайте его адрес через `KAFKA_BOOTSTRAP_SERVERS`, а через `KAFKA_TOPIC` укажите топик, доступный для чтения и записи. После проверки локальный контейнер можно остановить командой `docker stop kafka-examples`.

## Java

Понадобятся JDK 8 или новее и Maven 3.6.3 или новее. Целевая версия сборки — Java 8. Сборка проверена на JDK 25. В Windows команда `mvn -v` покажет, какой JDK использует Maven.

Из корня репозитория соберите оба запускаемых JAR.

```sh
mvn -f java/pom.xml package
```

Запустите [consumer](java/consumer/src/main/java/com/ruslanshevyrev/kafka/consumer/Consumer.java) и [producer](java/producer/src/main/java/com/ruslanshevyrev/kafka/producer/Producer.java) в отдельных терминалах.

```sh
java -jar java/consumer/target/kafka-consumer.jar
```
```sh
java -jar java/producer/target/kafka-producer.jar
```

В VS Code откройте корень репозитория с установленным **Extension Pack for Java** и дождитесь импорта Maven. Откройте `Consumer.java` или `Producer.java` и нажмите **Run** или **Debug** над методом `main`. Если IDE всё ещё подхватывает точку входа удалённого проекта, выполните **Java: Clean Java Language Server Workspace** из палитры команд.

## Python

Понадобится Python 3.8 или новее. Создайте виртуальное окружение из корня репозитория.

```sh
python -m venv .venv
```

Активируйте окружение в каждом терминале командой `.\.venv\Scripts\Activate.ps1` в PowerShell или `source .venv/bin/activate` в Bash. Установите зависимость один раз.

```sh
python -m pip install -r python/requirements.txt
```

Запустите [consumer](python/consumer/consumer.py) и [producer](python/producer/producer.py) в отдельных терминалах.

```sh
python python/consumer/consumer.py
```
```sh
python python/producer/producer.py
```

## Go

Понадобится Go 1.23 или новее. Модуль находится в [`go/`](go/go.mod), зависимости закреплены в `go.mod` и `go.sum`. Из корня репозитория запустите [consumer](go/consumer/main.go) и [producer](go/producer/main.go) в отдельных терминалах.

```sh
cd go
go run ./consumer
```
```sh
cd go
go run ./producer
```

Для проверки сборки выполните `go build ./...` из каталога `go/`. В VS Code с расширением Go откройте нужный `main.go` и нажмите **F5** для отладки или **Ctrl+F5** для запуска. Если VS Code предложит выбрать отладчик, выберите **Go**. При запросе на установку **Delve** подтвердите её.

## Настройка

Задайте переменные окружения в каждом терминале до запуска. Если переменная отсутствует, пример использует значение из таблицы.

| Переменная | По умолчанию | Назначение |
| --- | --- | --- |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Адреса брокеров через запятую |
| `KAFKA_TOPIC` | `kafka-examples` | Топик для отправки и чтения |
| `KAFKA_GROUP_ID` | `kafka-examples-java`, `kafka-examples-python` или `kafka-examples-go` | Группа consumer |
| `KAFKA_MESSAGE_KEY` | `example` | Ключ сообщения |
| `KAFKA_MESSAGE` | `Hello from Java!`, `Hello from Python!` или `Hello from Go!` | Текст сообщения |

Например, чтобы выбрать другой топик, выполните `$env:KAFKA_TOPIC = "my-topic"` в PowerShell или `export KAFKA_TOPIC=my-topic` в Bash. Для отладки в VS Code запустите IDE с нужным окружением или укажите переменные в конфигурации запуска. Примеры читают окружение процесса. Автоматической загрузки `.env` нет.

## Проверка обмена сообщениями

Сначала запустите consumer, затем producer. Для проверки между языками можно запустить Python consumer и Go producer или выбрать любую другую пару. Producer отправляет одно сообщение и после подтверждения от Kafka выводит партицию и смещение. Consumer выводит ключ и текст, сохраняет смещение после обработки и ждёт следующих сообщений до нажатия **Ctrl+C**.

Новая группа consumer начинает чтение с самого раннего доступного смещения. Существующая группа продолжает с сохранённого смещения. Чтобы перечитать сообщения, которые ещё хранятся в топике, задайте новый `KAFKA_GROUP_ID`.

<table>
	<tr>
		<td valign="center" width="49%"><img src="https://github.com/Ruslan-Shevyrev/Ruslan-Shevyrev/blob/main/logoRS/logo_mini.gif" title="logo"></td>
		<td valign="center" width="49%"><img src="https://github.com/Ruslan-Shevyrev/Ruslan-Shevyrev/blob/main/logoRS/logoRS_FULL.png" title="RuslanShevyrev"></td>
	</tr>
</table>
