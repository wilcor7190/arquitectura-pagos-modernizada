# Diagrama 04 — Secuencia: Pago E2E (CU-01)

```mermaid
sequenceDiagram
    autonumber
    actor C as Cliente
    participant CF as CloudFront+WAF
    participant GW as API Gateway
    participant BFF as BFF Mobile
    participant AUTH as Auth Service
    participant PAY as Payments
    participant FRAUD as Anti-Fraud
    participant ACL as Accounts-ACL
    participant LEG as Legacy OSB+Oracle
    participant K as MSK / Kafka
    participant L as Ledger
    participant N as Notifications

    C->>CF: POST /v1/payments<br/>Idempotency-Key, JWT
    CF->>GW: forward (TLS 1.3)
    GW->>AUTH: validate JWT
    AUTH-->>GW: claims OK
    GW->>BFF: route (rate-limited)
    BFF->>PAY: POST /payments
    PAY->>PAY: idempotency check (DB)
    PAY->>PAY: validate (monto, moneda, cuentas)
    PAY->>FRAUD: gRPC score(transaction)
    FRAUD-->>PAY: score=0.92 APPROVED (12ms)
    PAY->>ACL: reserve funds
    ACL->>LEG: SOAP reservaSaldo()
    LEG-->>ACL: OK
    ACL-->>PAY: reserved
    PAY->>PAY: persist + outbox event (1 TX)
    PAY-->>BFF: 201 Created (txId, status=AUTHORIZED)
    BFF-->>C: 201 + transactionId
    Note over PAY,K: outbox poller publica
    PAY->>K: payments.transaction.authorized
    K->>L: consume → asienta journal
    K->>N: consume → push + SMS
    K->>FRAUD: consume → análisis post
    Note over LEG,L: Settlement T+0 streaming
```

## SLOs por paso

| Paso | Latencia objetivo |
|---|---|
| WAF → API Gateway | < 30 ms |
| Auth (JWT) | < 20 ms |
| Idempotency check | < 10 ms |
| Validación dominio | < 5 ms |
| Anti-Fraud gRPC | < 80 ms (timeout 100) |
| ACL → Legacy | < 200 ms (timeout 1s) |
| Persist + outbox | < 30 ms |
| **Total p99** | **< 600 ms** |

## Garantías

- Idempotencia: misma `Idempotency-Key` retorna mismo resultado.
- Atomicidad: persistencia y outbox en misma transacción local.
- At-least-once: consumidores deben ser idempotentes (Inbox).
- Compensación: si ACL falla tras score, se publica `payments.transaction.reversed`.
