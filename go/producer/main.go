package main

import (
	"context"
	"fmt"
	"log"
	"time"

	"github.com/segmentio/kafka-go"

	"github.com/Ruslan-Shevyrev/kafka-examples/go/internal/config"
)

func main() {
	if err := send(); err != nil {
		log.Fatal(err)
	}
}

func send() error {
	ctx, cancel := context.WithTimeout(context.Background(), 60*time.Second)
	defer cancel()

	writer := &kafka.Writer{
		Addr:         kafka.TCP(config.Brokers()...),
		Topic:        config.Env("KAFKA_TOPIC", "kafka-examples"),
		Balancer:     &kafka.Murmur2Balancer{},
		RequiredAcks: kafka.RequireAll,
		BatchSize:    1,
		Completion: func(messages []kafka.Message, err error) {
			if err == nil {
				for _, message := range messages {
					fmt.Printf("Sent to %s partition=%d offset=%d\n",
						message.Topic, message.Partition, message.Offset)
				}
			}
		},
	}
	defer writer.Close()

	return writer.WriteMessages(ctx, kafka.Message{
		Key:   []byte(config.Env("KAFKA_MESSAGE_KEY", "example")),
		Value: []byte(config.Env("KAFKA_MESSAGE", "Hello from Go!")),
	})
}
