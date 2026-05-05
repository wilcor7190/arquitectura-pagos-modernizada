# 🏦 Modernización Plataforma de Pagos y Recaudos

> Del monolito Java/Oracle a microservicios cloud-native AWS — diseño arquitectónico completo + POC funcional bajo los 6 pilares del AWS Well-Architected Framework.

![Architecture](https://img.shields.io/badge/Architecture-microservices-blue)
![Cloud](https://img.shields.io/badge/Cloud-AWS-orange)
![Well-Architected](https://img.shields.io/badge/Well--Architected-6%20pillars%20%7C%204.0%2F5-green)
![Availability](https://img.shields.io/badge/Availability-99.95%25-brightgreen)
![TPS](https://img.shields.io/badge/TPS-2000%20sostenido-blue)
![TCO](https://img.shields.io/badge/TCO%203y-%2D67%25-success)
![Tests](https://img.shields.io/badge/Tests-84%20passing-success)
![License](https://img.shields.io/badge/License-MIT-yellow)

---

## 🎯 30 segundos

Una transacción de pago en el monolito legacy demora **~1.8s** contra OSB en horas pico. La arquitectura propuesta procesa la misma en **<600ms p99**, con **99.95% disponibilidad**, y reduce el TCO 3 años de **$12.2M\* a $3.95M (-67%, ahorro $8.25M)**.

\* Costo legacy estimado a partir de los supuestos del análisis (ver [analisis/04-kpis-objetivo.md](./analisis/04-kpis-objetivo.md)).

| Métrica | Legacy* | Modernizado |
|---|---:|---:|
| Disponibilidad | 99.5% | **99.95%** |
| TPS sostenible | 600 | **2.000** |
| TCO 3 años | $12.2M* | **$3.95M** (-67%) |

---

## 🚀 Cómo navegar este repo

```
📂 analisis/                  ← Contexto, drivers, KPIs, restricciones
📂 diseno/                    ← Solución, cloud, integración, IA, DevOps, observabilidad
📂 decisiones/                ← 20 ADRs en formato MADR
📂 diagramas/                 ← 13 diagramas duales (Mermaid + draw.io editable)
📂 vulnerabilidades/          ← 35 hallazgos en 7 dominios + threat model STRIDE
📂 costos/                    ← Supuestos, estimación mensual, TCO 3 años
📂 well-architected-review/   ← Scorecard 6 pilares + plan remediación
📂 caso-practico/             ← POC funcional payments-service (84 tests)
📄 ARQUITECTURA.md            ← Showroom técnico narrativo (18 secciones)
📄 RESUMEN-EJECUTIVO.md       ← 1 página para C-level
```

Comienza por: **[ARQUITECTURA.md](./ARQUITECTURA.md)** (deep-dive técnico) o **[RESUMEN-EJECUTIVO.md](./RESUMEN-EJECUTIVO.md)** (vista C-level).

---

## ✨ Lo que demuestra este proyecto

**1. Decisiones arquitectónicas defendidas** — 20 ADRs en formato MADR con opciones consideradas, trade-offs explícitos y validación medible. Cada ADR cita los pilares Well-Architected impactados.

**2. Migración legacy realista** — Strangler Fig 24 meses, 3 olas (8% → 25-40% → 100% TPS), sin big-bang. ACL + Debezium CDC desde Oracle, cutover por feature flag con shadow comparison.

**3. POC funcional, no solo papel** — `payments-service` con **84/84 tests passing** (75 unitarios + 9 integración con Testcontainers reales: PostgreSQL + Kafka + Redis). Hexagonal pragmática (ADR-020), Outbox transaccional, idempotencia SHA-256, RFC 7807, Swagger UI ejecutable.

**4. Honestidad técnica** — costos legacy marcados como **estimación a partir de supuestos** (no contractuales), limitaciones documentadas, trade-offs explícitos, decisiones pragmáticas defendidas (ADR-020).

---

## 🏗️ Arquitectura en 1 diagrama

```mermaid
flowchart LR
  CLI([Clientes]) --> CF[CloudFront+WAF]
  CF --> APIGW[API Gateway] --> BFF[Channel BFF]
  BFF --> PAY[Payments] --> FRAUD[Anti-Fraud]
  PAY --> ACL[Accounts ACL] --> LEG[(Legacy OSB+Oracle)]
  PAY --> AURORA[(Aurora PostgreSQL)]
  PAY --> REDIS[(Redis)]
  PAY --> MSK[(MSK Kafka)]
  MSK --> LEDGER[Ledger]
  MSK --> NOTIF[Notifications]
  MSK --> RECON[Reconciliation]
```

| Capa | Stack |
|---|---|
| Edge | CloudFront + WAF + Shield |
| API | API Gateway / Kong + OAuth2 |
| Cómputo | Amazon EKS + Karpenter |
| Mensajería | Amazon MSK (Kafka) + EventBridge / SNS+SQS |
| Datos | Aurora PostgreSQL Multi-AZ + DynamoDB + ElastiCache Redis + S3/Glacier |
| Integración legacy | Anti-Corruption Layer + Debezium CDC desde Oracle |
| Observabilidad | OpenTelemetry + AMP + AMG + CloudWatch + X-Ray |
| Seguridad | KMS + Secrets Manager + IRSA + GuardDuty + Security Hub |
| CI/CD | GitHub Actions + ArgoCD (GitOps) + Terraform + Helm |
| IA | Amazon Bedrock (Claude) + servidor MCP custom + RAG OpenSearch |

Diagramas detallados: [/diagramas/](./diagramas/) (13 Mermaid + 13 draw.io editables).

---

## 💰 Economía del sistema

| Métrica | Legacy* | Modernizado | Δ |
|---|---:|---:|---:|
| Disponibilidad | 99.5% | 99.95% | +0.45 pp |
| TPS sostenible | 600 | 2.000 | +233% |
| Latencia p99 E2E | 1.8 s | <600 ms | -67% |
| Costo mensual | ~$333k* | $45-78k | -77% a -86% |
| TCO 3 años | $12.2M* | $3.95M | **-67% (ahorro $8.25M)** |
| Costo por transacción | n/d | $0.00037 | — |
| RTO / RPO DR | n/d | 30 min / 5 min | — |

\* Costo legacy estimado a partir de los supuestos del análisis (ver [/analisis/04-kpis-objetivo.md](./analisis/04-kpis-objetivo.md)). No es un dato contractual.

Detalle de supuestos: [costos/00-supuestos.md](./costos/00-supuestos.md). TCO completo: [costos/02-tco-3-anios.md](./costos/02-tco-3-anios.md).

---

## 🛡️ AWS Well-Architected — Scorecard

```mermaid
xychart-beta
    title "AWS Well-Architected — Scorecard (madurez 0-5)"
    x-axis ["Op. Excellence", "Security", "Reliability", "Performance", "Cost", "Sustainability"]
    y-axis "Score" 0 --> 5
    bar [4, 4, 5, 4, 4, 3]
```

**Promedio: 4.0 / 5** · Reliability 5 (Multi-AZ + Aurora Global + DR Pilot Light) · Sustainability 3 (oportunidad: Graviton + métricas carbono).

| Pilar | Score | Highlight |
|---|---:|---|
| Operational Excellence | 4 | GitOps + runbooks + game days planificados |
| Security | 4 | 4 críticos abiertos en plan T1 (impide score 5) |
| Reliability | **5** | Multi-AZ + DR Pilot Light + Saga + Outbox + idempotencia |
| Performance Efficiency | 4 | Karpenter + p99 < 600ms target medible |
| Cost Optimization | 4 | FinOps weekly + showback + anomaly detection |
| Sustainability | 3 | Graviton-ready, faltan métricas activas de carbono |

**Promedio: 4.0 / 5** | Plan a 12 meses para 4.5+: [well-architected-review/07-plan-remediacion.md](./well-architected-review/07-plan-remediacion.md).

---

## 🎬 Roadmap de migración

| Fase | Meses | Foco | TPS migrado |
|---|---|---|---|
| **Fase 1 — Fundaciones + Ola 1** | 0-9 | Landing zone, EKS, MSK, CI/CD, Notifications, Catalog, Auth, ACL+CDC | 8% |
| **Fase 2 — Ola 2** | 9-15 | Recaudos, Anti-Fraud, Customer 360 | 25-40% |
| **Fase 3 — Ola 3 + Decommission** | 15-24 | Payments P2P/P2B, Ledger, Settlement, Reconciliation; apagar OSB | 100% |

Strangler Fig sin big-bang: [diseno/integracion-middleware/05-roadmap-migracion.md](./diseno/integracion-middleware/05-roadmap-migracion.md), [diagrama timeline](./diagramas/md/12-migracion-strangler-fig.md).

---

## 🧪 POC payments-service — 84/84 tests passing

Microservicio Spring Boot que materializa los ADRs principales (001 microservicios, 007 PostgreSQL, 008 Kafka, 020 Hexagonal pragmática).

| Aspecto | Valor |
|---|---|
| Stack | Spring Boot 3.3 + Java 17 LTS + PostgreSQL 16 + Kafka KRaft + Redis 7 |
| Patrones | Hexagonal pragmática ([ADR-020](./decisiones/ADR-020-hexagonal-pragmatica.md)), **Outbox transaccional**, idempotencia SHA-256, RFC 7807 |
| Tests | **84/84 passing** = 75 unitarios + 9 integración con **Testcontainers reales** |
| Cobertura | JaCoCo cumplido sin bajar thresholds (domain 80%+, application 75%+) |
| Bugs reales corregidos | 3 — Docker pipe Windows, JPQL nullable Hibernate 6, configuración Testcontainers |

```mermaid
flowchart LR
  HTTP[HTTP] --> REST[REST Adapter]
  REST --> APP[Application Layer]
  APP --> DOM[Domain]
  APP --> REPO[Repository Port] --> PG[(PostgreSQL)]
  APP --> OUT[Outbox Port] --> PG
  APP --> IDM[Idempotency Port] --> RD[(Redis)]
  SCHED[Outbox Publisher] --> KFK[(Kafka)]
  SCHED --> PG
```

**Probarlo en 60 segundos:**
```bash
cd caso-practico
docker compose up -d
# http://localhost:8080/swagger-ui.html
```

README detallado: [caso-practico/README.md](./caso-practico/README.md). Arquitectura del POC: [caso-practico/docs/architecture.md](./caso-practico/docs/architecture.md).

---

## ⚠️ Limitaciones honestas

| Tema | Honestidad |
|---|---|
| Costo legacy | Estimación a partir de supuestos del análisis, no es un dato contractual |
| DR multi-Region | Diseñado Pilot Light pero no dimensionado en costo (RTO 30 min cabe en multi-AZ) |
| POC pruebas de carga | Diseño teórico para 2k TPS; no hay validación empírica con load testing |
| Hexagonal | Pragmática (ADR-020), no purista — decisión consciente y defendida |
| Migración real | Es diseño + POC; no hay ejecución productiva |

---

## 📚 Documentación por audiencia

| Si eres... | Empieza por |
|---|---|
| **CTO / decisor** | [ARQUITECTURA.md](./ARQUITECTURA.md) + [RESUMEN-EJECUTIVO.md](./RESUMEN-EJECUTIVO.md) |
| **Arquitecto evaluador** | [/decisiones/](./decisiones/) (20 ADRs) + [/well-architected-review/](./well-architected-review/) |
| **Tech lead / dev** | [/caso-practico/README.md](./caso-practico/README.md) + [/diseno/arquitectura-solucion/](./diseno/arquitectura-solucion/) |
| **SRE / Ops** | [/diseno/observabilidad/](./diseno/observabilidad/) + [/diseno/devops-cicd/](./diseno/devops-cicd/) |
| **CISO / Seguridad** | [/vulnerabilidades/](./vulnerabilidades/) + [/diseno/diseno-cloud/06-seguridad-cloud.md](./diseno/diseno-cloud/06-seguridad-cloud.md) |

---

## 📁 Estructura del repo

```
arquitectura-pagos-modernizada/
├── README.md                   ← este archivo (portada)
├── ARQUITECTURA.md             ← showroom técnico narrativo
├── RESUMEN-EJECUTIVO.md        ← 1 página C-level
├── LICENSE                     ← MIT
├── .gitignore
├── setup-github.sh             ← script publicación GitHub
├── analisis/                   ← contexto, drivers, KPIs (5 docs)
├── diseno/
│   ├── arquitectura-solucion/  ← bounded contexts, microservicios
│   ├── diseno-cloud/           ← AWS, networking, HA, DR
│   ├── integracion-middleware/ ← Strangler Fig, ACL, CDC
│   ├── ia-aplicada/            ← Bedrock + MCP + RAG
│   ├── devops-cicd/            ← GitHub Actions + ArgoCD + Terraform
│   └── observabilidad/         ← OTel + SLOs + alertas
├── decisiones/                 ← 20 ADRs MADR
├── diagramas/
│   ├── md/                     ← 13 Mermaid
│   └── drawio/                 ← 13 editables
├── vulnerabilidades/           ← 7 dominios + STRIDE (35 hallazgos)
├── costos/                     ← supuestos, mensual, TCO 3y, optimizaciones
├── well-architected-review/    ← 6 pilares + plan remediación
└── caso-practico/              ← POC payments-service (84 tests)
```

---

## 🎯 ¿Por qué este proyecto vale la pena?

- ✅ **Pensamiento arquitectónico** — 20 ADRs documentados con opciones rechazadas y trade-offs.
- ✅ **Cloud nativo justificado** — sin sobre-ingeniería; cada servicio AWS elegido contra alternativas.
- ✅ **Migración legacy realista** — Strangler Fig con timeline accionable, no hand-waving.
- ✅ **Decisiones validadas contra los 6 pilares** Well-Architected (scorecard 4.0/5).
- ✅ **Foco en costos** — TCO 3 años con supuestos explícitos, no estimaciones de servilleta.
- ✅ **POC funcional** con **84 tests passing** y Swagger ejecutable, no solo diagramas.
- ✅ **Honestidad técnica** — supuestos marcados, limitaciones documentadas, trade-offs explícitos.
- ✅ **Documentación para 5 audiencias** — del CTO al CISO, cada uno tiene punto de entrada.

---

## 👤 Autor

**William Fernando Corredor Avendaño**

- GitHub: [github.com/wilcor7190](https://github.com/wilcor7190)
- LinkedIn: _(placeholder)_
- Email: wilcor7190@gmail.com

---

_Licencia: [MIT](./LICENSE) — 2026._
