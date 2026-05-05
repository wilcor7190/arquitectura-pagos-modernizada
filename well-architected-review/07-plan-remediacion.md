# Plan de Remediación Consolidado

## Por horizonte

### T1 (mes 0-3) — Quick wins críticos

| ID | Acción | Pilar | Esfuerzo |
|---|---|---|---|
| ID-02 | SCP MFA obligatoria roles privilegiados | Security | S |
| RT-02 | NetworkPolicy default-deny | Security | S |
| DAT-05 | S3 Object Lock en audit | Security | S |
| DAT-02 | Habilitar rotación KMS automática | Security | S |
| API-04 | Idempotency-Key obligatoria | Security/Reliability | S |
| API-03 | Schema validation API GW | Security | S |
| RED-04 | Reemplazar bastion por SSM Session Manager | Security | S |
| COST-02 | Auto-shutdown no-prod weekends | Cost | S |
| SUST-01 | Habilitar Carbon Footprint dashboard | Sustainability | S |

### T2 (mes 3-6) — Estructurales

| ID | Acción | Pilar | Esfuerzo |
|---|---|---|---|
| DAT-01 | Tokenización PAN | Security | M |
| ID-01 | Refinar IAM least-privilege | Security | M |
| API-01 | Fix BOLA + tests authz | Security | M |
| ID-03 | Rotación JWK | Security | M |
| OE-01 | Game day mensual de runbooks | Operational | M |
| PERF-01 | Pruebas carga nightly k6/Locust | Performance | M |
| RT-04 | Falco runtime detection | Security | M |

### T3 (mes 6-12) — Madurez

| ID | Acción | Pilar | Esfuerzo |
|---|---|---|---|
| OE-02 | AWS FIS chaos productivo | Operational | M |
| SUST-04 | Política data minimization + delete | Sustainability | M |
| SUST-05 | Graviton 70% workloads | Sustainability | M |
| SC-02 | SLA patching critical 24h enforced | Security | M |
| OE-04 | Dev portal + onboarding 3 días | Operational | M |

## Métricas de seguimiento

| KPI | Baseline | Target 6m | Target 12m |
|---|---|---|---|
| Críticas abiertas | 4 | 0 | 0 |
| Altas abiertas | 12 | < 5 | 0 |
| MTTR | n/a | < 30 min | < 20 min |
| Costo/tx | n/a | < $0.0008 | < $0.0006 |
| % Graviton | 0% | 30% | 50% |
| % Spot | 0% | 50% | 70% |
| Cobertura tests E2E | n/a | 70% | 85% |

## Gobernanza

- Review mensual con CTO + arquitectura + seguridad + FinOps.
- Tablero ejecutivo con score por pilar y trend.
- Auditoría externa anual.
