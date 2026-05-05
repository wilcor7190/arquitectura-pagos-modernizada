# ADR-002: Patrón de Transacciones Distribuidas — Saga Orquestada + Outbox

- **Estado:** Aceptado
- **Fecha:** 2026-05-04
- **Decisores:** Líder Arquitectura, Tech Lead Pagos
- **Pilares Well-Architected impactados:** Reliability, Operational Excellence

## Contexto

Un pago E2E toca múltiples servicios (Payments, Anti-Fraud, Accounts-ACL/Legacy, Ledger, Notifications). 2PC sobre el legacy no es viable. Necesitamos consistencia eventual con compensación segura.

## Drivers

- Sin XA contra Oracle legacy.
- Idempotencia obligatoria (DT-01).
- Auditabilidad de cada paso.
- Recuperación automática ante fallo intermedio.

## Opciones consideradas

1. **2PC/XA distribuido** — fuerte consistencia pero acopla y bloquea.
2. **Saga coreografiada (eventos puros)** — bajo acoplamiento, lógica difusa.
3. **Saga orquestada (orquestador en Payments) + Outbox** — control central, trazabilidad.
4. **Workflow engine (Temporal/Step Functions)** — robusto, pero infra adicional.

## Decisión

**Elegimos Opción 3**: Saga orquestada implementada dentro de `payments-service` (estado en Aurora) + patrón **Outbox** para publicación atómica de eventos. Para flujos largos (settlement, reconciliation) evaluaremos Step Functions en futuras fases.

## Consecuencias

### Positivas
- Trazabilidad lineal del flujo (estado en una sola BD).
- Compensación explícita y testeable.
- Outbox garantiza at-least-once sin perder consistencia local.

### Negativas / Trade-offs
- Lógica de orquestación concentrada en Payments (acopla parcialmente).
- Outbox requiere CDC (Debezium) o poller propio.

### Neutras
- Migración futura a Temporal posible sin romper contratos.

## Comparación

| Criterio | 2PC | Saga coreog. | Saga orq.+Outbox | Temporal |
|---|---|---|---|---|
| Consistencia | Fuerte | Eventual | Eventual | Eventual |
| Trazabilidad | Alta | Baja | Alta | Muy Alta |
| Acoplamiento | Alto | Bajo | Medio | Medio |
| Operación | Compleja | Simple | Media | Media-Alta |
| Costo infra | Alto | Bajo | Bajo | Medio |

## Validación

- 0% pérdida de eventos medida por reconciliación entre outbox y Kafka.
- Tasa de compensación < 0.5% transacciones.

## Referencias

- Richardson, Microservices Patterns, cap. Saga.
- Debezium Outbox Event Router.
