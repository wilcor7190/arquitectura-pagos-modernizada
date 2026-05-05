# Pilar 6 — Sustainability

## Score: 3 / 5

## Fortalezas

- Migración de DC on-prem a cloud reduce emisiones (sharing economy).
- Graviton (ARM) ~60% menos energía vs x86 (objetivo 50% workloads).
- Right-sizing continuo + Karpenter consolidación.
- S3 lifecycle agresivo (calientes → fríos → Glacier).
- Caching agresivo (CloudFront, Redis) reduce compute repetido.
- Spot reduce desperdicio de flota AWS.

## Hallazgos

| # | Hallazgo | Severidad |
|---|---|---|
| SUST-01 | Sin métrica explícita de carbono / energía | Media |
| SUST-02 | No se considera región de menor carbono en selección | Media |
| SUST-03 | Logs y traces verbosos (ingest masivo de datos) | Baja |
| SUST-04 | Sin política de eliminación de datos no usados | Media |

## Remediaciones

| Acción | Esfuerzo | Plazo |
|---|---|---|
| Activar AWS Customer Carbon Footprint Tool en CFO dashboard | S | T1 |
| Evaluar región con mejor mix energético dentro de cumplimiento residencia | M | T2 |
| Sampling más agresivo + retención reducida en logs no críticos | S | T1 |
| Política data minimization + delete pipelines | M | T3 |
| Ampliar Graviton a 70% workloads (objetivo a 18m) | M | T4 |

## Score 3 justificación

La arquitectura es sustainability-friendly por defecto (Graviton, lifecycle), pero no hay métricas formales ni objetivos de carbono. Para 4-5: instrumentar y reportar reducción anual con baseline cuantificada.
