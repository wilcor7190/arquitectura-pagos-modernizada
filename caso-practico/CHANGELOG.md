# Changelog

All notable changes to the Payments Service are documented here.
Format: [Keep a Changelog](https://keepachangelog.com/en/1.0.0/)
Versioning: [Semantic Versioning](https://semver.org/spec/v2.0.0.html)

## [Unreleased]

## [1.0.0] - 2026-05-04

### Added
- POST /v1/transactions with idempotency (Redis, SHA-256 body hash)
- GET /v1/transactions/{id} with 404 Problem Details
- GET /v1/transactions with pagination and status/date filters
- Hexagonal architecture: domain layer with zero Spring/JPA dependencies
- Outbox Pattern: atomic persistence of transaction + event in same DB transaction
- KafkaOutboxPublisher: scheduled async publishing with retry (max 5 attempts)
- Flyway migrations: V1 transactions, V2 outbox, V3 indexes
- RFC 7807 Problem Details for all error responses
- OpenAPI 3.0 documentation via springdoc-openapi + Swagger UI
- Micrometer metrics: counters, timers, gauges for Prometheus
- Structured JSON logs with correlationId and transactionId (Logstash encoder)
- Spring Actuator: /health/liveness, /health/readiness, /prometheus
- Docker multi-stage build (JDK 17 Alpine builder + JRE 17 Alpine runtime)
- docker-compose.yml: PostgreSQL 16, Kafka KRaft, Redis 7
- Unit tests: TransactionTest, MoneyTest, CurrencyTest, AccountIdTest, CreateTransactionServiceTest
- JaCoCo coverage with 80% minimum on domain layer
- GitHub Actions CI: build, test, security scan (Trivy), Docker build

[Unreleased]: https://github.com/banca/payments-service/compare/v1.0.0...HEAD
[1.0.0]: https://github.com/banca/payments-service/releases/tag/v1.0.0
