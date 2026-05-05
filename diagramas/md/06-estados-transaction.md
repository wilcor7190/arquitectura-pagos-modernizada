# Diagrama 06 — Estados: Ciclo de vida de Transaction

```mermaid
stateDiagram-v2
    [*] --> CREATED: POST /payments

    CREATED --> VALIDATED: validation OK
    CREATED --> REJECTED: validation fail (monto/moneda/cuenta)

    VALIDATED --> AUTHORIZED: score>=0.8 AND funds OK
    VALIDATED --> REJECTED: score<0.5
    VALIDATED --> REVIEW: 0.5<=score<0.8
    REVIEW --> AUTHORIZED: manual approve (compliance)
    REVIEW --> REJECTED: manual reject

    AUTHORIZED --> SETTLED: settlement T+0 OK
    AUTHORIZED --> REVERSED: settlement fail OR timeout

    SETTLED --> [*]
    REJECTED --> [*]
    REVERSED --> [*]

    note right of REVERSED
        Compensación Saga
        - Libera fondos en ACL
        - Publica evento reversed
        - Notifica al cliente
    end note

    note right of REVIEW
        Cola humana (compliance)
        - SLA: 4 horas
        - Bloquea fondos
    end note
```

## Eventos emitidos por transición

| De → A | Evento publicado |
|---|---|
| → CREATED | `payments.transaction.created` |
| → AUTHORIZED | `payments.transaction.authorized` |
| → SETTLED | `payments.transaction.settled` |
| → REJECTED | `payments.transaction.rejected` |
| → REVERSED | `payments.transaction.reversed` |
| → REVIEW | `compliance.review.requested` |

## Timeouts

| Estado | Timeout | Acción |
|---|---|---|
| CREATED | 5s | → REJECTED por validación tardía |
| VALIDATED | 10s | → REVERSED |
| AUTHORIZED | 60s sin settle | → REVERSED + alerta |
| REVIEW | 4h | → REJECTED automático |
