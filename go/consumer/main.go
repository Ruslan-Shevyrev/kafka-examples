package main

import (
	"context"
	"errors"
	"fmt"
	"log"
	"os"
	"os/signal"

	"github.com/segmentio/kafka-go"

	"github.com/Ruslan-Shevyrev/kafka-examples/go/internal/config"
)

func main() {
	ctx, stop := signal.NotifyContext(context.Background(), os.Interrupt)
	defer stop()

	if err := consume(ctx); err != nil && !errors.Is(err, context.Canceled) {
		log.Fatal(err)
	}
}

func consume(ctx context.Context) error {
	reader := kafka.NewReader(kafka.ReaderConfig{
		Brokers:     config.Brokers(),
		Topic:       config.Env("KAFKA_TOPIC", "kafka-examples"),
		GroupID:     config.Env("KAFKA_GROUP_ID", "kafka-examples-go"),
		StartOffset: kafka.FirstOffset,
	})
	defer reader.Close()

	for {
		message, err := reader.FetchMessage(ctx)
		if err != nil {
			return fmt.Errorf("fetch message: %w", err)
		}

		if _, err := fmt.Printf("%s partition=%d offset=%d key=%s value=%s\n",
			message.Topic, message.Partition, message.Offset, message.Key, message.Value); err != nil {
			return fmt.Errorf("print message: %w", err)
		}

		if err := reader.CommitMessages(ctx, message); err != nil {
			return fmt.Errorf("commit offset: %w", err)
		}
	}
}
