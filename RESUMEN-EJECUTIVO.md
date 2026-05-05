# Resumen Ejecutivo — Plataforma de Pagos Modernizada

**Fecha:** 2026-05-04
**Audiencia:** C-level, Comité de Arquitectura, Riesgo, Compliance, FinOps

## 1. Diagnóstico (5 bullets)

- Monolito Java + Oracle + OSB de 11 años procesa 7M tx/día con disponibilidad 99.5% y MTTR 4h+.
- Time-to-market para canales digitales: 6-9 meses; deploys de 4-6 semanas con ventana de 8h.
- Costos legacy: ~$4M/año (60% licencias Oracle/WebLogic).
- Sin observabilidad correlacionada, sin idempotencia, escalabilidad solo vertical (techo 600 TPS).
- Riesgo regulatorio creciente: Java 6 EOL, 87 CVEs sin parche, deuda PCI-DSS.

## 2. Solución propuesta

Microservicios cloud-native event-driven en AWS, con Strangler Fig para coexistencia 24 meses.

```mermaid
flowchart LR
    Cli((Cliente))
    Cli --> CF[CloudFront+WAF] --> APIGW[API Gateway] --> BFF[Channel BFF]
    BFF --> PAY[Payments] --> FRAUD[Anti-Fraud]
    PAY --> ACL[Accounts-ACL] --> LEG[(Legacy OSB+Oracle)]
    PAY --> MSK[(MSK Kafka)]
    MSK --> LEDGER[Ledger] & NOTIF[Notifications] & RECON[Reconciliation]
    PAY --> AURORA[(Aurora PG)]
```

- **EKS + Karpenter** + **Aurora PostgreSQL** + **MSK Kafka** + **DynamoDB/Redis/OpenSearch**.
- **Strangler Fig** + **ACL** + **Debezium CDC** desde Oracle (sin tocar legacy).
- **Saga orquestada + Outbox** para consistencia + **idempotencia** obligatoria.
- **Observabilidad OTel + AMP/AMG/X-Ray**, GitOps con **ArgoCD**, IaC **Terraform**.
- **DR Pilot Light multi-región** con Aurora Global DB y DDB Global Tables (RTO 30 min).

## 3. Top 3 decisiones críticas

| # | Decisión | ADR |
|---|---|---|
| 1 | Estilo: microservicios cloud-native event-driven en EKS + MSK | [ADR-001](./decisiones/ADR-001-estilo-arquitectonico.md) |
| 2 | Migración Strangler Fig + ACL + CDC (24 meses, sin big-bang) | [ADR-011](./decisiones/ADR-011-migracion-legacy.md) |
| 3 | Aurora PostgreSQL Multi-AZ + Aurora Global DB para DR | [ADR-007](./decisiones/ADR-007-bd-transaccional.md) |

## 4. Estimación de costos

| Métrica | Valor |
|---|---|
| Run-rate base | **~$45,000/mes** |
| Run-rate alto (1500 TPS) | **~$78,000/mes** |
| TCO AWS 3 años | **~$3.95M** |
| TCO Legacy 3 años | **~$12.2M** |
| Ahorro acumulado 3 años | **~$8.25M (-67%)** |
| Costo por transacción | $0.00037 (objetivo < $0.0008) |

Ver detalle: [costos/01-estimacion-mensual.md](./costos/01-estimacion-mensual.md), [costos/02-tco-3-anios.md](./costos/02-tco-3-anios.md).

## 5. Roadmap de migración (3 fases)

| Fase | Meses | Foco | TPS migrado |
|---|---|---|---|
| **Fase 1 — Fundaciones + Ola 1** | 0-9 | Landing zone, EKS, MSK, CI/CD, Notifications, Catalog, Auth, ACL, CDC | 8% |
| **Fase 2 — Ola 2** | 9-15 | Recaudos, Anti-Fraud, Customer360 | 25-40% |
| **Fase 3 — Ola 3 + Decommission** | 15-24 | Payments P2P/P2B, Ledger, Settlement, Reconciliation; apagar OSB | 100% |

Detalle: [roadmap-migracion.md](./diseno/integracion-middleware/05-roadmap-migracion.md), [diagrama Strangler Fig](./diagramas/md/12-migracion-strangler-fig.md).

## 6. Top 5 riesgos con mitigación

| # | Riesgo | Probabilidad | Impacto | Mitigación |
|---|---|---|---|---|
| 1 | Incidente productivo durante cutover | Media | Alto | Canary + shadow comparison + rollback < 5 min |
| 2 | Skill gap del equipo | Alta | Medio | Programa upskilling 12m + partner cloud + comunidades de práctica |
| 3 | Resistencia / fatiga organizacional | Media | Medio | Quick wins trimestrales, OKRs alineados, comms ejecutivo |
| 4 | Sobrecostos cloud no previstos | Media | Medio | FinOps weekly + Budgets + Anomaly Detection + showback |
| 5 | Compromiso supply chain | Baja | Alto | SLSA 3 + cosign + SBOM + admission policy |

## 7. Scorecard Well-Architected

```mermaid
%%{init: {"radar": {"axisScale": 5}} }%%
radar
    title Well-Architected Scorecard
    "Operational Excellence" : 4
    "Security" : 4
    "Reliability" : 5
    "Performance Efficiency" : 4
    "Cost Optimization" : 4
    "Sustainability" : 3
```

**Promedio: 4.0 / 5** | Objetivo 12 meses: 4.5+

Detalle por pilar: [well-architected-review/](./well-architected-review/README.md)

## 8. Auto-checklist (entregables)

- [x] Todas las carpetas existen con contenido (analisis, diseno, decisiones, diagramas, vulnerabilidades, costos, well-architected-review)
- [x] `README.md` raíz con índice navegable
- [x] Cada subcarpeta tiene su README
- [x] 13 diagramas en Mermaid + drawio (con mismo nombre base)
- [x] 19 ADRs en formato MADR
- [x] Estimación de costos con supuestos explícitos (00-supuestos.md)
- [x] 7 carpetas de vulnerabilidades, mínimo 5 hallazgos cada una (35 totales)
- [x] Threat Model STRIDE
- [x] Scorecard Well-Architected en los 6 pilares con remediación
- [x] Roadmap migración Strangler Fig 24 meses
- [x] Ningún `.md` supera 200 líneas
- [x] Cada decisión cita pilar(es) Well-Architected
- [x] Trade-offs explícitos en ADRs

## 9. Próximos pasos

1. Aprobación ejecutiva del plan (Comité de Arquitectura + CFO).
2. Ejecutar T1 quick wins de seguridad (MFA, NetworkPolicy, Object Lock, KMS rotación).
3. Kickoff de fundaciones cloud (landing zone + EKS + MSK).
4. Selección de 2 squads piloto para Ola 1.
5. Pen test independiente baseline antes de cutover Ola 3.
