# Diagrama 12 — Migración Strangler Fig (timeline 24 meses)

```mermaid
gantt
    title Roadmap Strangler Fig - 24 meses
    dateFormat  YYYY-MM-DD
    axisFormat %b-%y

    section Fundaciones
    Landing Zone + Cuentas        :done, f1, 2026-05-01, 60d
    EKS + Karpenter + Mesh        :active, f2, after f1, 60d
    MSK + Schema Registry         :f3, after f1, 45d
    CI/CD + GitOps + Observ.      :f4, after f1, 75d

    section Ola 1 (soporte)
    Notifications service         :o1a, 2026-09-01, 60d
    Catalog service               :o1b, 2026-09-15, 60d
    Channel BFF (canal nuevo)     :o1c, 2026-10-01, 90d
    Auth/IdP                      :o1d, 2026-11-01, 90d
    ACL accounts-acl              :o1e, 2026-11-15, 90d
    CDC Debezium fase 1           :o1f, 2026-12-15, 60d

    section Ola 2 (transaccional medio)
    Recaudos P2G                  :o2a, 2027-02-01, 90d
    Anti-Fraud ML                 :o2b, 2027-02-15, 120d
    Customer 360                  :o2c, 2027-03-15, 90d
    Recaudos completo             :o2d, 2027-05-01, 90d

    section Ola 3 (core)
    Payments P2P (canary)         :o3a, 2027-08-01, 120d
    Ledger v1                     :o3b, 2027-09-01, 120d
    Payments P2B                  :o3c, 2027-12-01, 120d
    Settlement T+0                :o3d, 2028-01-01, 90d
    Reconciliation streaming      :o3e, 2028-02-01, 90d

    section Decommission
    OSB → off (gradual)           :d1, 2028-04-01, 90d
    Monolito → reducción          :d2, 2028-05-01, 60d
```

## Hitos clave

| Mes | Hito |
|---|---|
| 6 | Landing zone + plataforma operativa |
| 9 | Primer servicio productivo (Notifications) |
| 12 | Auth + ACL + CDC en producción |
| 15 | Recaudos P2G migrado |
| 18 | Anti-Fraud ML productivo, Customer360 vivo |
| 21 | Pagos P2P canary |
| 24 | OSB apagado, monolito reducido al stub mínimo |

## Métrica de progreso (% TPS migrado)

```
Mes  6:  0%   (solo plataforma)
Mes 12:  8%   (notif, catalog, auth, BFF)
Mes 15: 25%  (+ recaudos P2G + fraud)
Mes 18: 40%  (+ recaudos completo + customer360)
Mes 21: 70%  (+ payments P2P)
Mes 24: 100% (+ payments P2B + settlement + reconciliation)
```
