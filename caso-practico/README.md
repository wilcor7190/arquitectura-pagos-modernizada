# Payments Service — POC funcional

![Java 17](https://img.shields.io/badge/Java-17-orange)
![Spring Boot 3.3](https://img.shields.io/badge/Spring%20Boot-3.3-green)
![Maven](https://img.shields.io/badge/Maven-3.9+-blue)
![Docker](https://img.shields.io/badge/Docker-Compose-blue)
![Tests](https://img.shields.io/badge/Tests-84%20passing-success)
![License](https://img.shields.io/badge/License-MIT-yellow)

Microservicio de procesamiento de transacciones de pago. **Caso práctico del POC de Modernización de Plataforma de Pagos**. Implementa las decisiones arquitectónicas de los ADR-001 (microservicios cloud-native event-driven), ADR-007 (PostgreSQL transaccional), ADR-008 (Kafka) y ADR-020 (Hexagonal pragmática).

> Contexto mayor: ver [ARQUITECTURA.md](../ARQUITECTURA.md) en la raíz del repo.

## Hook 30 segundos

- **84/84 tests passing** — 75 unitarios sin Spring + 9 integración con **Testcontainers reales** (PostgreSQL 16 + Kafka KRaft + Redis 7).
- **Hexagonal pragmática (ADR-020)**: dominio Java puro verificado (0 imports framework), `application/services/` con `@Service` + `@Transactional`.
- **Patrones de producción**: Outbox transaccional, idempotencia SHA-256 en Redis, RFC 7807 Problem Details, OpenAPI 3 + Swagger UI.

## TL;DR — Probarlo en 60 segundos

```bash
cd caso-practico
docker compose up -d
# Esperar ~60 segundos a que arranque todo
open http://localhost:8080/swagger-ui.html
```

## Que hace este servicio

- **POST /v1/transactions** — Crea transacciones de pago con idempotencia garantizada via Redis
- **GET /v1/transactions/{id}** — Consulta el estado de una transaccion
- **GET /v1/transactions** — Lista transacciones con filtros y paginacion
- Publica eventos `payments.transaction.created` a Kafka via patron **Outbox** (atomico con la DB)

## Stack Tecnologico

| Componente | Tecnologia |
|---|---|
| Lenguaje | Java 17 LTS |
| Framework | Spring Boot 3.3.x |
| Persistencia | PostgreSQL 16 + Spring Data JPA |
| Migraciones DB | Flyway 10.x |
| Mensajeria | Apache Kafka (KRaft mode) |
| Cache Idempotencia | Redis 7 |
| API Docs | springdoc-openapi 2.6 (Swagger UI) |
| Observabilidad | Micrometer + Prometheus |
| Logs | Logstash Logback Encoder (JSON estructurado) |
| Tests | JUnit 5 + Mockito + AssertJ + Testcontainers |

## Como correrlo

### Opcion 1: Docker Compose (recomendado — todo incluido)

```bash
docker compose up -d
```

Servicios disponibles:
- API + Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health
- Prometheus: http://localhost:8080/actuator/prometheus

### Opcion 2: Maven local (requiere PostgreSQL + Kafka + Redis corriendo)

```bash
cp .env.example .env
# Editar .env con tus credenciales locales
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

### Opcion 3: Solo compilar y probar unitarios

```bash
mvn clean test -Dtest='*Test' -DfailIfNoTests=false
```

## Probar el API

### Via Swagger UI (recomendado)

1. Abrir http://localhost:8080/swagger-ui.html
2. Click en `POST /v1/transactions` > "Try it out"
3. El ejemplo ya viene prellenado — solo click en "Execute"

### Via curl

**Crear transaccion (201 Created):**
```bash
curl -X POST http://localhost:8080/v1/transactions \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: $(uuidgen)" \
  -d '{"sourceAccountId":"CO001122334455667788","destinationAccountId":"CO009988776655443322","amount":1500.50,"currency":"COP"}'
```

**Consultar transaccion (200 OK):**
```bash
curl http://localhost:8080/v1/transactions/{id}
```

**Listar con filtros (200 OK):**
```bash
curl "http://localhost:8080/v1/transactions?status=CREATED&page=0&size=10"
```

Ver mas ejemplos en [docs/api-examples.md](docs/api-examples.md)

## Arquitectura (Hexagonal / Ports & Adapters)

```mermaid
graph LR
  HTTP[HTTP Client] -->|REST| REST[REST Adapter]
  REST -->|Command/Query| APP[Application Layer]
  APP -->|Domain Logic| DOM[Domain Model]
  APP -->|Port Out| REPO[Repository Port]
  APP -->|Port Out| OUTBOX[Outbox Port]
  APP -->|Port Out| IDMP[Idempotency Port]
  REPO -->|JPA| PG[(PostgreSQL)]
  OUTBOX -->|JPA| PG
  IDMP -->|Redis| RD[(Redis)]
  SCHED[Outbox Publisher] -->|Kafka| KFK[(Kafka)]
  SCHED -->|JPA| PG
```

Ver diagrama completo en [docs/architecture.md](docs/architecture.md)

## Decisiones Tecnicas

| Decisión | ADR |
|---|---|
| Microservicios cloud-native event-driven | [ADR-001](../decisiones/ADR-001-estilo-arquitectonico.md) |
| PostgreSQL como DB transaccional | [ADR-007](../decisiones/ADR-007-bd-transaccional.md) |
| Kafka como broker de eventos | [ADR-008](../decisiones/ADR-008-broker-eventos.md) |
| Hexagonal pragmática (dominio puro, services anotados) | [ADR-020](../decisiones/ADR-020-hexagonal-pragmatica.md) |
| Patrón Outbox transaccional | [docs/architecture.md](docs/architecture.md) |

## Tests — 84/84 passing

```bash
# Unitarios (75, sin infraestructura, ~3s)
mvn test -Dtest='*Test' -DfailIfNoTests=false

# Suite completa (75 unit + 9 integration con Testcontainers reales, ~40s)
mvn verify

# Con reporte JaCoCo
mvn test jacoco:report
# Reporte en: target/site/jacoco/index.html
```

| Suite | Tests | Detalle |
|---|---|---|
| Unitarios (Surefire) | **75** | `AccountIdTest`, `CurrencyTest`, `MoneyTest`, `TransactionTest`, `CreateTransactionServiceTest`, `TransactionCreatedEventTest` |
| Integración (Failsafe) | **9** | `TransactionControllerIntegrationTest` con PostgreSQL 16 + Kafka KRaft + Redis 7 vía Testcontainers |

Cobertura: domain 80%+, application 75%+, global 70% — verificada en cada `mvn verify` por JaCoCo (sin bajar thresholds).

## Limitaciones (honestas)

- Sin pruebas de carga reales — el diseño se justifica para 2k TPS pero no se ha validado empíricamente.
- Sin autenticación/autorización — la maneja el API Gateway (ADR-010).
- Sin conversión de moneda — solo validación de código ISO 4217.
- Sin multi-tenant.
- Hexagonal **pragmática**, no purista (ver [ADR-020](../decisiones/ADR-020-hexagonal-pragmatica.md) — decisión consciente, no descuido).

## Proximos pasos

1. Tests de integracion con Testcontainers en pipeline CI
2. Circuit breaker con Resilience4j para dependencias externas
3. Tracing distribuido con OpenTelemetry + Jaeger
4. Schema Registry (Avro) para eventos Kafka
5. Endpoint de health checks extendidos por dependencia
