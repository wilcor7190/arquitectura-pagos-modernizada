# ADR-008: Broker de Eventos — Amazon MSK (Kafka) + EventBridge

- **Estado:** Aceptado
- **Fecha:** 2026-05-04
- **Decisores:** Tech Lead Plataforma, Líder Arquitectura
- **Pilares Well-Architected impactados:** Reliability, Performance Efficiency, Operational Excellence

## Contexto

Eventos de dominio en alto volumen (4000 eventos/s en pico) + fan-out simple para notificaciones.

## Drivers

- Throughput sostenido > 5k msgs/s.
- Schema enforcement (Avro/Schema Registry).
- Replay y retención 7 días+.
- Ordenamiento por partition key.
- Integración con stack AWS y open Kafka clients.

## Opciones consideradas

1. **MSK (Kafka managed)** — open API, replay, schema registry.
2. **Kinesis Data Streams** — managed, pero menor ecosistema.
3. **MSK Serverless** — auto-scale, mayor costo en estado estable.
4. **EventBridge + SNS+SQS** — bueno fan-out simple, no para event store.
5. **RabbitMQ** — más simple, sin event sourcing.

## Decisión

**Elegimos MSK** para eventos de dominio críticos y **EventBridge + SNS+SQS** para fan-out simple (notificaciones, integraciones operacionales). El uso es complementario.

## Consecuencias

### Positivas
- Open Kafka API → portabilidad.
- Schema Registry confluent para validación.
- Replay para recuperación y audit.
- EventBridge resuelve casos simples sin sobre-ingeniería.

### Negativas / Trade-offs
- Operación Kafka requiere skill (mitigado por managed).
- Dos brokers que mantener mentalmente; clara guía de uso.

## Comparación

| Criterio | MSK | Kinesis | MSK Serverless | EventBridge |
|---|---|---|---|---|
| API estándar | Kafka | AWS | Kafka | AWS |
| Throughput alto | Sí | Sí | Sí | Limitado |
| Schema | Sí | Glue | Sí | Sí |
| Costo baseline | Medio | Medio | Alto | Bajo |
| Replay | Sí (retención) | 7d max | Sí | No |

## Validación

- Latencia end-to-end p99 < 200 ms.
- 0 pérdidas medidas con `min.insync.replicas=2`.

## Referencias
- AWS MSK Best Practices.
