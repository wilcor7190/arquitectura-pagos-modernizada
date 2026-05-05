# 02 — Bounded Contexts (DDD estratégico)

## Mapa de contextos

| Bounded Context | Responsabilidad | Tipo (DDD) |
|---|---|---|
| Payments | Pagos P2P, P2B, validación, autorización | Core |
| Recaudos | Pago de servicios y obligaciones | Core |
| Anti-Fraud | Scoring sub-segundo + reglas + ML | Core |
| Ledger | Asiento contable inmutable, doble partida | Core |
| Settlement | Liquidación con redes y bancos | Soporte |
| Reconciliation | Conciliación streaming T+0 | Soporte |
| Accounts-ACL | Anti-Corruption Layer hacia core legacy | Soporte |
| Catalog | Convenios, comercios, tarifas | Soporte |
| Notifications | Multicanal push/SMS/email/webhook | Genérico |
| Auth/Identity | OAuth 2.0 + OIDC + consent | Genérico |
| Channel-BFF | Adaptación por canal (móvil, web, B2B) | Soporte |
| Customer 360 | Vista consolidada de cliente | Soporte |
| Compliance | KYC/AML/sanctions screening | Core |
| Analytics | Datos para BI y ML | Genérico |

## Context Map

```mermaid
flowchart LR
    BFF[Channel-BFF]
    PAY[Payments]
    REC[Recaudos]
    ACL[Accounts-ACL]
    LEDGER[Ledger]
    FRAUD[Anti-Fraud]
    SETTLE[Settlement]
    RECON[Reconciliation]
    NOTIF[Notifications]
    AUTH[Auth]
    CAT[Catalog]
    COMP[Compliance]
    LEGACY[(Legacy Core)]

    BFF -->|U/D| PAY
    BFF -->|U/D| REC
    BFF -->|U/D| AUTH
    PAY -->|Conformist| ACL
    REC -->|Conformist| ACL
    ACL -->|ACL pattern| LEGACY
    PAY -->|Customer-Supplier| FRAUD
    PAY -->|Pub/Sub| LEDGER
    PAY -->|Pub/Sub| NOTIF
    PAY -->|Pub/Sub| RECON
    REC -->|Pub/Sub| LEDGER
    SETTLE -->|consume| LEDGER
    RECON -->|consume| LEDGER
    PAY -->|Customer-Supplier| COMP
    REC -->|Shared Kernel| CAT
```

## Tipos de relaciones

- **Customer-Supplier**: Payments depende de Anti-Fraud y Compliance.
- **Conformist**: Payments/Recaudos consumen Accounts-ACL sin negociar contrato.
- **ACL (Anti-Corruption Layer)**: Accounts-ACL traduce SOAP/Oracle del legacy a modelo limpio.
- **Pub/Sub**: Eventos de dominio entre core (Payments → Ledger, Notifications, Reconciliation).
- **Shared Kernel**: Catalog comparte modelo de convenios entre Recaudos y Settlement.

## Ownership por equipo

| Equipo | Contextos |
|---|---|
| Squad Pagos | Payments, Anti-Fraud |
| Squad Recaudos | Recaudos, Catalog |
| Squad Core Bancario | Accounts-ACL, Ledger, Settlement, Reconciliation |
| Squad Canales | Channel-BFF, Notifications |
| Squad Plataforma | Auth, Compliance, Customer 360 |
| Squad Datos | Analytics |
