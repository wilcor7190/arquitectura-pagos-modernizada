package com.banca.payments;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main entry point for the Payments Service microservice.
 *
 * Implements:
 * - ADR-001: Cloud-native event-driven microservice
 * - ADR-007: PostgreSQL transactional persistence
 * - ADR-008: Kafka event streaming via Outbox pattern
 * - Hexagonal (Ports & Adapters) architecture
 */
@SpringBootApplication
@EnableScheduling
public class PaymentsServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentsServiceApplication.class, args);
    }
}
