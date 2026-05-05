# Pilar 1 — Operational Excellence

## Score: 4 / 5

## Fortalezas

- GitOps (ArgoCD) + IaC (Terraform) → cambios declarativos, auditables.
- Observabilidad 3-pilar con OTel → MTTR esperado < 30 min.
- Runbooks documentados, alertas con severidad clara.
- DORA metrics integradas en CI/CD.
- Game days trimestrales planificados.

## Hallazgos

| # | Hallazgo | Severidad | Pilar refs |
|---|---|---|---|
| OE-01 | Runbooks aún en draft, no probados en game day | Media | RT-04, RB-001..012 |
| OE-02 | Sin chaos engineering recurrente productivo | Media | — |
| OE-03 | Documentación arquitectura sin owners claros | Baja | — |
| OE-04 | Onboarding dev tarda 2 semanas (objetivo: 3 días) | Media | — |

## Remediaciones

| Acción | Esfuerzo | Owner | Plazo |
|---|---|---|---|
| Validar runbooks en chaos game day mensual | M | SRE | T2 |
| Implementar AWS FIS escenarios productivos | M | SRE | T3 |
| Asignar owners por servicio (CODEOWNERS) | S | Plataforma | T1 |
| Inner-source platform docs + dev portal | M | Plataforma | T2 |

## Score 4 justificación

Cumple expectativas con base sólida (GitOps, IaC, observabilidad). Falta endurecer runbooks probados y chaos productivo continuo para llegar a 5.
