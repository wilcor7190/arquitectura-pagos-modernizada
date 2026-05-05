# 🏛️ Arquitectura — Modernización Plataforma de Pagos y Recaudos

> Showroom técnico-narrativo. Para la versión más comercial ver [README.md](./README.md). Para el detalle por dominio entrar a `/decisiones/`, `/diseno/` y `/well-architected-review/`.

## Tabla de contenidos

1. [🎯 Resumen ejecutivo](#1--resumen-ejecutivo)
2. [🩺 Diagnóstico del legacy](#2--diagnóstico-del-legacy)
3. [🎯 Drivers arquitectónicos](#3--drivers-arquitectónicos)
4. [🧭 Visión de la solución (C4 Contexto)](#4--visión-de-la-solución-c4-contexto)
5. [🏛️ Arquitectura lógica (C4 Contenedores)](#5--arquitectura-lógica-c4-contenedores)
6. [☁️ Arquitectura cloud AWS (despliegue)](#6--arquitectura-cloud-aws-despliegue)
7. [🔗 Estrategia de integración con legacy (Strangler Fig)](#7--estrategia-de-integración-con-legacy-strangler-fig)
8. [🤖 IA aplicada](#8--ia-aplicada)
9. [🔄 DevOps y CI/CD](#9--devops-y-cicd)
10. [👁️ Observabilidad](#10--observabilidad)
11. [🛡️ Seguridad — Threat Model STRIDE](#11--seguridad--threat-model-stride)
12. [💰 Economía del sistema](#12--economía-del-sistema)
13. [📊 AWS Well-Architected Review](#13--aws-well-architected-review)
14. [🧪 Caso práctico — POC payments-service](#14--caso-práctico--poc-payments-service)
15. [🎬 Roadmap de migración](#15--roadmap-de-migración)
16. [⚠️ Riesgos top 5 con mitigación](#16--riesgos-top-5-con-mitigación)
17. [🔍 Top 10 ADRs resumidos](#17--top-10-adrs-resumidos)
18. [📚 Apéndices](#18--apéndices)

---

## 1. 🎯 Resumen ejecutivo

Modernizar el monolito Java + Oracle + OSB de la plataforma de pagos hacia **microservicios cloud-native event-driven en AWS**, con migración progresiva **Strangler Fig (24 meses, 3 olas)**, sin big-bang. La arquitectura está validada contra los **6 pilares del AWS Well-Architected Framework** (scorecard 4.0/5).

| Dimensión | Legacy* | Modernizado | Δ |
|---|---:|---:|---:|
| Disponibilidad | 99.5% | **99.95%** | +0.45 pp |
| TPS sostenible | 600 | **2.000** | +233% |
| Latencia p99 E2E | 1.8 s | **<600 ms** | -67% |
| TCO 3 años | $12.2M* | **$3.95M** | **-67% / ahorro $8.25M** |
| RTO / RPO DR | n/d | **30 min / 5 min** | — |

\* Costo y métricas legacy son **estimaciones a partir de los supuestos del análisis** (ver [analisis/04-kpis-objetivo.md](./analisis/04-kpis-objetivo.md)). No son datos contractuales.

---

## 2. 🩺 Diagnóstico del legacy

| Síntoma | Evidencia | Riesgo |
|---|---|---|
| Escalabilidad solo vertical | Techo medido 600 TPS | Caídas en picos de quincena |
| Deploys de 4-6 semanas con ventana 8h | Calendario release histórico | TTM bloqueado |
| Sin observabilidad correlacionada | MTTR 4h+ | Riesgo regulatorio |
| Sin idempotencia | Duplicados ante retry | Pérdida monetaria |
| Java 6 EOL + 87 CVEs sin parche | Inventario seguridad | Cumplimiento PCI-DSS |
| Costos legacy ~$4M/año (60% licencias)* | Análisis [analisis/02-diagnostico-legacy.md](./analisis/02-diagnostico-legacy.md) | OPEX no escalable |

\* Costo estimado a partir de los supuestos del análisis.

**Detalle:** [analisis/02-diagnostico-legacy.md](./analisis/02-diagnostico-legacy.md)

---

## 3. 🎯 Drivers arquitectónicos

| Cat | ID | Driver | KPI |
|---|---|---|---|
| Negocio | DN-01 | TTM canales nuevos | < 6 semanas |
| Negocio | DN-02 | Procesar 1500-2000 TPS pico | 2.000 TPS sostenido |
| Negocio | DN-03 | Disponibilidad bancaria | ≥ 99.95% |
| Técnico | DT-01 | Despliegues independientes 0 downtime | Deploy diario |
| Técnico | DT-04 | Separación testeable | 80%+ cobertura dominio |
| Técnico | DT-05 | Latencia p99 E2E | < 600 ms |
| Operación | DOps-01 | MTTR | < 30 min |
| Operación | DOps-02 | Observabilidad correlacionada | Trace ID end-to-end |
| Seguridad | DS-01 | PCI-DSS, ISO 27001 | Sin findings críticos |

**Detalle:** [analisis/03-drivers-restricciones.md](./analisis/03-drivers-restricciones.md), [analisis/04-kpis-objetivo.md](./analisis/04-kpis-objetivo.md)

---

## 4. 🧭 Visión de la solución (C4 Contexto)

```mermaid
flowchart LR
  CLI([Cliente Web/Mobile])
  PARTNER([Aliados / Bancos])
  REG([Reguladores])

  PLAT(("Plataforma Pagos\nModernizada"))

  LEG[(Legacy OSB+Oracle\nen coexistencia)]
  CARD[Redes de tarjetas]
  ACH[ACH / Real-time rails]
  MAIL[Notificaciones SMS/Email/Push]

  CLI -->|HTTPS| PLAT
  PARTNER -->|API/B2B| PLAT
  PLAT -->|Auth/Tarjeta| CARD
  PLAT -->|Compensación| ACH
  PLAT -->|Eventos| MAIL
  PLAT -->|Strangler Fig| LEG
  PLAT -->|Reportes| REG
```

Diagrama editable: [diagramas/drawio/01-c4-contexto.drawio](./diagramas/drawio/01-c4-contexto.drawio).

---

## 5. 🏛️ Arquitectura lógica (C4 Contenedores)

```mermaid
flowchart TB
  CLI([Clientes])
  CLI --> CF[CloudFront + WAF]
  CF --> APIGW[API Gateway]
  APIGW --> BFF[Channel BFF]

  BFF --> AUTH[Auth/MFA]
  BFF --> PAY[Payments Service]
  BFF --> CAT[Catalog]
  BFF --> CUST[Customer 360]

  PAY --> FRAUD[Anti-Fraud]
  PAY --> ACL[Accounts ACL]
  ACL --> LEG[(Legacy OSB+Oracle)]

  PAY --> AURORA[(Aurora PostgreSQL)]
  PAY --> REDIS[(Redis Idempotencia)]
  PAY --> MSK[(MSK Kafka)]

  MSK --> LEDGER[Ledger]
  MSK --> NOTIF[Notifications]
  MSK --> RECON[Reconciliation]
  MSK --> DDB[(DynamoDB Eventos)]
```

**Bounded contexts:** Payments, Recaudos, Anti-Fraud, Accounts (ACL legacy), Customer 360, Ledger, Notifications, Reconciliation. Ver [diseno/arquitectura-solucion/02-bounded-contexts.md](./diseno/arquitectura-solucion/02-bounded-contexts.md) y catálogo en [03-microservicios-catalogo.md](./diseno/arquitectura-solucion/03-microservicios-catalogo.md).

ADRs relacionados: [ADR-001](./decisiones/ADR-001-estilo-arquitectonico.md), [ADR-002](./decisiones/ADR-002-transacciones-distribuidas.md), [ADR-003](./decisiones/ADR-003-comunicacion-servicios.md).

---

## 6. ☁️ Arquitectura cloud AWS (despliegue)

```mermaid
flowchart TB
  subgraph "AWS us-east-1 — Primary"
    direction TB
    CFD[CloudFront + WAF + Shield]
    APIG[API Gateway / Kong]
    subgraph "VPC"
      subgraph "AZ-a"
        EKSA[EKS nodes Karpenter]
      end
      subgraph "AZ-b"
        EKSB[EKS nodes Karpenter]
      end
      subgraph "AZ-c"
        EKSC[EKS nodes Karpenter]
      end
      AUR[(Aurora PG\nMulti-AZ)]
      MSKA[(MSK 3 brokers)]
      RDS[(ElastiCache Redis)]
      DDBP[(DynamoDB)]
    end
  end

  subgraph "AWS us-west-2 — DR (Pilot Light)"
    AURG[(Aurora Global DB Reader)]
    DDBG[(DynamoDB Global Tables)]
  end

  CFD --> APIG --> EKSA
  APIG --> EKSB
  APIG --> EKSC
  EKSA --> AUR
  EKSA --> MSKA
  EKSA --> RDS
  EKSA --> DDBP
  AUR -->|replicación| AURG
  DDBP -->|replicación| DDBG
```

- **Cómputo:** EKS + Karpenter (autoscaling node-level), Spot-capable.
- **Persistencia:** Aurora PostgreSQL Multi-AZ (3 nodos), DynamoDB para alta escritura, ElastiCache Redis (idempotencia), S3 + Glacier (archivado).
- **Mensajería:** Amazon MSK 3 brokers (eventos críticos), EventBridge / SNS+SQS (fan-out simple).
- **DR:** Pilot Light multi-Region — Aurora Global DB + DynamoDB Global Tables. RTO 30 min, RPO 5 min (ADR-009).

ADRs: [ADR-005](./decisiones/ADR-005-cloud-provider.md), [ADR-006](./decisiones/ADR-006-estrategia-computo.md), [ADR-009](./decisiones/ADR-009-dr-bcp.md). Detalle: [diseno/diseno-cloud/](./diseno/diseno-cloud/).

---

## 7. 🔗 Estrategia de integración con legacy (Strangler Fig)

```mermaid
flowchart LR
  CLI([Canales]) --> APIGW[API Gateway]
  APIGW -->|Funcionalidades migradas| NEW[Microservicios Nuevos]
  APIGW -->|Funcionalidades pendientes| ACL[Anti-Corruption Layer]
  ACL -->|SOAP/JDBC| LEG[(Legacy OSB+Oracle)]
  LEG -->|CDC Debezium| MSK[(Kafka)]
  MSK --> NEW
  NEW -->|Compensación| ACL
```

- **ACL (Anti-Corruption Layer):** traduce DTOs modernos ↔ contratos OSB SOAP / Oracle PL/SQL.
- **CDC con Debezium:** captura cambios de Oracle en tiempo real (latencia 500ms-2s) y los publica en Kafka.
- **Cutover por feature flag** — sin big-bang. Un canary por servicio nuevo, con shadow traffic para comparación silenciosa antes del switch.

Detalle: [diseno/integracion-middleware/](./diseno/integracion-middleware/), [ADR-011](./decisiones/ADR-011-migracion-legacy.md).

---

## 8. 🤖 IA aplicada

Tres casos de uso priorizados con ROI medible:

| Caso | Tecnología | Beneficio esperado |
|---|---|---|
| Chatbot transaccional (autoservicio) | Bedrock Claude + MCP + RAG sobre OpenSearch | -30% tickets nivel 1 |
| Copiloto de soporte para agentes | Claude vía MCP server custom | -40% tiempo resolución |
| Detección de fraude asistida | Claude + features ML clásicos | +12% recall fraude |

**MCP server custom** orquesta el acceso a APIs internas (consultas, reembolsos, KYC) con control granular y trazabilidad por agente IA.

Detalle: [diseno/ia-aplicada/](./diseno/ia-aplicada/), ADRs [ADR-013](./decisiones/ADR-013-estrategia-ia.md) y [ADR-014](./decisiones/ADR-014-patron-mcp.md).

---

## 9. 🔄 DevOps y CI/CD

```mermaid
flowchart LR
  DEV([Desarrollador]) -->|push| GH[GitHub]
  GH -->|trigger| GHA[GitHub Actions]
  GHA --> BUILD[Build + Tests]
  BUILD --> SCAN[SAST / Trivy / SBOM]
  SCAN --> SIGN[cosign sign + SLSA]
  SIGN --> REG[ECR/GHCR]
  REG --> ARGO[ArgoCD]
  ARGO -->|GitOps| EKS[(EKS)]
  EKS --> ROLL[Argo Rollouts canary]
```

- **Pipeline:** GitHub Actions con SAST, Trivy fs+image, SBOM CycloneDX, cosign signing, SLSA provenance level 3.
- **GitOps:** ArgoCD reconciliando manifests Helm + Kustomize.
- **Estrategia despliegue:** canary + shadow comparison + auto-rollback si error rate > 1% o p99 > umbral.
- **IaC:** Terraform por capa (network, plataforma, datos, observabilidad), Helm para Kubernetes.

ADRs: [ADR-015](./decisiones/ADR-015-cicd-tooling.md), [ADR-016](./decisiones/ADR-016-iac-tooling.md), [ADR-017](./decisiones/ADR-017-estrategia-despliegue.md). Detalle: [diseno/devops-cicd/](./diseno/devops-cicd/).

---

## 10. 👁️ Observabilidad

**Tres pilares correlacionados** vía OpenTelemetry + AMP/AMG/X-Ray:

| Pilar | Stack | SLOs |
|---|---|---|
| Logs | Logstash JSON + CloudWatch + Loki | Retención 30d hot / 1y warm |
| Métricas | Micrometer → Prometheus / AMP | Disponibilidad 99.95%, p99 < 600ms |
| Trazas | OTel SDK → X-Ray + Tempo | Sampling 10% + 100% errores |

**SLOs por servicio** con error budget mensual; alertas multi-burn-rate (Google SRE Workbook). Runbooks por alerta versionados en `/diseno/observabilidad/03-alertas-y-runbooks.md`.

Detalle: [diseno/observabilidad/](./diseno/observabilidad/), [ADR-018](./decisiones/ADR-018-stack-observabilidad.md), [ADR-019](./decisiones/ADR-019-politica-logs.md).

---

## 11. 🛡️ Seguridad — Threat Model STRIDE

```mermaid
flowchart LR
  subgraph "Boundaries"
    EDGE[Edge: WAF + Shield]
    APIB[API Boundary: Gateway + mTLS]
    SVCB[Service Mesh: mTLS interno]
    DATA[Data: KMS + envelope encryption]
  end

  S[Spoofing\nMFA + IRSA] --> APIB
  T[Tampering\nSignatures + Outbox] --> SVCB
  R[Repudiation\nAudit + WORM S3] --> DATA
  I[Info Disclosure\nKMS + tokenization] --> DATA
  D[DoS\nWAF + rate limit] --> EDGE
  E[Elevation Privilege\nIRSA + least-priv] --> SVCB
```

**35 hallazgos** clasificados (Críticos 4, Altos 14, Medios 13, Bajos 4) en 7 dominios: red, identidad, datos, API, runtime, supply-chain, aplicación.

| Dominio | Hallazgos | Críticos | Mitigación destacada |
|---|---|---|---|
| Identidad | 5 | 2 | MFA obligatorio + IRSA + rotación KMS |
| Datos | 5 | 1 | Envelope KMS + tokenización + Object Lock |
| API | 5 | 1 | OAuth2 + rate limit + request signing |
| Red | 5 | 0 | NetworkPolicy + PrivateLink + segmentación |
| Runtime | 5 | 0 | Distroless + read-only FS + admission |
| Supply Chain | 5 | 0 | SLSA 3 + cosign + SBOM + verify on admit |
| Aplicación | 5 | 0 | Bean Validation + RFC 7807 + DAST |

Detalle: [vulnerabilidades/](./vulnerabilidades/), [vulnerabilidades/threat-model-stride.md](./vulnerabilidades/threat-model-stride.md).

---

## 12. 💰 Economía del sistema

| Métrica | Legacy* | Modernizado | Comentario |
|---|---:|---:|---|
| Costo mensual | ~$333k* | $45-78k | Run-rate base / pico 1500 TPS |
| TCO 3 años | $12.2M* | **$3.95M** | Ahorro $8.25M (-67%) |
| Costo por transacción | n/d | **$0.00037** | Objetivo < $0.0008 cumplido |

\* Costos legacy son estimaciones a partir de los supuestos del análisis. No son cifras contractuales.

**Optimizaciones aplicadas:** Savings Plans (compute), Aurora I/O Optimized donde aplica, Spot para workloads tolerantes (batch ETL, build agents), tiering S3 → Glacier para archivado, right-sizing trimestral con Compute Optimizer.

Supuestos detallados: [costos/00-supuestos.md](./costos/00-supuestos.md). Estimación: [costos/01-estimacion-mensual.md](./costos/01-estimacion-mensual.md). TCO: [costos/02-tco-3-anios.md](./costos/02-tco-3-anios.md).

---

## 13. 📊 AWS Well-Architected Review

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

| Pilar | Score | Highlights |
|---|---:|---|
| Operational Excellence | 4 | GitOps + runbooks + game days planificados |
| Security | 4 | 4 críticos abiertos en plan T1 (impide score 5) |
| Reliability | **5** | Multi-AZ + DR Pilot Light + Saga + Outbox + idempotencia |
| Performance Efficiency | 4 | Karpenter + p99 < 600ms target medible |
| Cost Optimization | 4 | FinOps weekly + showback + anomaly detection |
| Sustainability | 3 | Graviton-ready, faltan métricas activas de carbono |

**Promedio: 4.0 / 5**. Plan a 12 meses para alcanzar 4.5+: [well-architected-review/07-plan-remediacion.md](./well-architected-review/07-plan-remediacion.md).

---

## 14. 🧪 Caso práctico — POC payments-service

POC funcional que materializa los ADRs principales:

| Aspecto | Decisión / Estado |
|---|---|
| Stack | Spring Boot 3.3 + Java 17 LTS + PostgreSQL 16 + Kafka KRaft + Redis 7 |
| Estilo | Hexagonal **pragmática** ([ADR-020](./decisiones/ADR-020-hexagonal-pragmatica.md)) — dominio puro verificado, services con `@Service`/`@Transactional` |
| Patrones de producción | Outbox transaccional, idempotencia SHA-256 en Redis, RFC 7807 Problem Details, OpenAPI 3 + Swagger UI |
| Tests | **84/84 passing** = 75 unitarios sin Spring + 9 integración con **Testcontainers reales** (Postgres + Kafka + Redis) |
| JaCoCo | Cumplido sin bajar thresholds (domain 80%+, application 75%+, global 70%) |
| Bugs reales corregidos durante validación | 3 — Docker pipe Windows, JPQL `:param IS NULL` con Instant nullable en Hibernate 6, configuración Testcontainers |

**Probarlo en 60 segundos:** `cd caso-practico && docker compose up -d` → http://localhost:8080/swagger-ui.html.

Detalle: [caso-practico/README.md](./caso-practico/README.md), [caso-practico/docs/architecture.md](./caso-practico/docs/architecture.md).

---

## 15. 🎬 Roadmap de migración

```mermaid
gantt
    title Strangler Fig — 24 meses
    dateFormat  YYYY-MM-DD
    section Fase 1 - Fundaciones + Ola 1
    Landing zone + EKS + MSK :2026-06-01, 90d
    CI/CD + IaC               :2026-07-01, 60d
    Notif/Catalog/Auth/ACL+CDC:2026-08-01, 180d
    section Fase 2 - Ola 2
    Recaudos                  :2027-03-01, 90d
    Anti-Fraud                :2027-04-01, 120d
    Customer360               :2027-05-01, 120d
    section Fase 3 - Ola 3 + Decommission
    Payments P2P/P2B          :2027-09-01, 150d
    Ledger + Settlement       :2027-11-01, 120d
    Apagar OSB                :2028-04-01, 60d
```

| Fase | Meses | Foco | TPS migrado |
|---|---|---|---|
| **Fase 1** | 0-9 | Fundaciones + Ola 1 (low-risk) | 8% |
| **Fase 2** | 9-15 | Ola 2 (medium-risk) | 25-40% |
| **Fase 3** | 15-24 | Ola 3 + Decommission OSB | 100% |

Detalle: [diseno/integracion-middleware/05-roadmap-migracion.md](./diseno/integracion-middleware/05-roadmap-migracion.md).

---

## 16. ⚠️ Riesgos top 5 con mitigación

| # | Riesgo | Prob | Impacto | Mitigación |
|---|---|---|---|---|
| 1 | Incidente productivo durante cutover | Media | Alto | Canary + shadow comparison + rollback < 5 min |
| 2 | Skill gap del equipo | Alta | Medio | Programa upskilling 12m + partner cloud + comunidades de práctica |
| 3 | Resistencia / fatiga organizacional | Media | Medio | Quick wins trimestrales, OKRs alineados, comms ejecutivo |
| 4 | Sobrecostos cloud no previstos | Media | Medio | FinOps weekly + Budgets + Anomaly Detection + showback |
| 5 | Compromiso supply chain | Baja | Alto | SLSA 3 + cosign + SBOM + admission policy verify |

---

## 17. 🔍 Top 10 ADRs resumidos

| # | Decisión | Por qué importa | Link |
|---|---|---|---|
| 001 | Microservicios cloud-native event-driven | Define el estilo arquitectónico base | [ADR-001](./decisiones/ADR-001-estilo-arquitectonico.md) |
| 002 | Saga orquestada + Outbox | Consistencia distribuida sin 2PC | [ADR-002](./decisiones/ADR-002-transacciones-distribuidas.md) |
| 005 | AWS como cloud primario | Catálogo, madurez, ecosistema | [ADR-005](./decisiones/ADR-005-cloud-provider.md) |
| 007 | Aurora PostgreSQL Multi-AZ | DB transaccional con HA y Global DB | [ADR-007](./decisiones/ADR-007-bd-transaccional.md) |
| 008 | Amazon MSK Kafka | Broker eventos críticos | [ADR-008](./decisiones/ADR-008-broker-eventos.md) |
| 009 | DR Pilot Light multi-Region | RTO 30 min sin duplicar costo | [ADR-009](./decisiones/ADR-009-dr-bcp.md) |
| 011 | Strangler Fig + ACL + CDC | Sin big-bang | [ADR-011](./decisiones/ADR-011-migracion-legacy.md) |
| 015 | GitHub Actions + ArgoCD | Pipeline + GitOps | [ADR-015](./decisiones/ADR-015-cicd-tooling.md) |
| 018 | OTel + AMP/AMG/X-Ray | Observabilidad correlacionada | [ADR-018](./decisiones/ADR-018-stack-observabilidad.md) |
| 020 | Hexagonal pragmática | Decisión consciente del POC | [ADR-020](./decisiones/ADR-020-hexagonal-pragmatica.md) |

Lista completa de los 20 ADRs en [decisiones/](./decisiones/).

---

## 18. 📚 Apéndices

### Glosario rápido

| Término | Significado |
|---|---|
| ACL | Anti-Corruption Layer — traduce contratos legacy a modelo moderno |
| CDC | Change Data Capture — propaga cambios de Oracle a Kafka |
| Outbox | Patrón para publicación atómica de eventos junto a la escritura DB |
| IRSA | IAM Roles for Service Accounts — credenciales finas por pod EKS |
| MCP | Model Context Protocol — estándar Anthropic para agentes IA |
| SLO | Service Level Objective — promesa de calidad medible |
| SLSA | Supply-chain Levels for Software Artifacts |
| Saga | Patrón para transacciones distribuidas vía compensaciones |

### Referencias

- AWS Well-Architected Framework + Microservices Lens.
- Newman, "Building Microservices" (2nd ed., O'Reilly).
- Vernon, "Implementing Domain-Driven Design".
- Google SRE Workbook — error budgets y multi-burn-rate alerts.
- ThoughtWorks Tech Radar — patrones Strangler Fig, Outbox, Idempotency Key.
- Anthropic — Model Context Protocol spec.

### Documentos cruzados

- Diagnóstico y KPIs: [analisis/](./analisis/)
- Diseños por dominio: [diseno/](./diseno/)
- 20 ADRs: [decisiones/](./decisiones/)
- 13 diagramas: [diagramas/](./diagramas/)
- 35 hallazgos seguridad: [vulnerabilidades/](./vulnerabilidades/)
- 6 pilares Well-Architected: [well-architected-review/](./well-architected-review/)
- POC funcional: [caso-practico/](./caso-practico/)
- Resumen 1 página: [RESUMEN-EJECUTIVO.md](./RESUMEN-EJECUTIVO.md)
