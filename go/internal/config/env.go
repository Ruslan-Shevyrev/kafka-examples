package config

import (
	"os"
	"strings"
)

func Env(name, fallback string) string {
	if value, ok := os.LookupEnv(name); ok {
		return value
	}
	return fallback
}

func Brokers() []string {
	brokers := strings.Split(Env("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092"), ",")
	for index := range brokers {
		brokers[index] = strings.TrimSpace(brokers[index])
	}
	return brokers
}
