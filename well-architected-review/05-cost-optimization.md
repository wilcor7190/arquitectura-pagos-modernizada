# Pilar 5 — Cost Optimization

## Score: 4 / 5

## Fortalezas

- Run-rate estimado $45k-$78k/mes vs ~$340k/mes legacy.
- Savings Plans 1y + RI Aurora 3y + Spot 70% + Graviton 50%.
- Tagging FinOps (Owner, CostCenter, App, Environment).
- Anomaly detection + Budgets + showback por squad.
- DynamoDB On-Demand para spikes; S3 Intelligent-Tiering.
- Pilot Light DR (15-20% del prod, no doble).

## Métricas

| KPI | Objetivo |
|---|---|
| Costo/tx | < $0.0008 (estimado $0.00037) |
| Cobertura SP/RI baseline | ≥ 80% |
| % Spot | ≥ 60% |
| % Graviton | ≥ 50% |
| Tagging | 100% |

## Hallazgos

| # | Hallazgo | Severidad |
|---|---|---|
| COST-01 | Reservas Aurora 3y ata flujo de caja | Media |
| COST-02 | Sin auto-shutdown ambientes no-prod fines de semana | Baja |
| COST-03 | Logs costos podrían superar 8% si verbosity sube | Baja |

## Remediaciones

| Acción | Esfuerzo | Plazo |
|---|---|---|
| Cron Lambda apaga Dev/QA fines de semana | S | T1 |
| Sampling agresivo INFO logs (1% endpoints hot) | S | T1 |
| Revisión trimestral de coverage SP/RI | continuo | continuo |

## Score 4 justificación

Plan FinOps maduro. Para 5: gobernanza ejecutándose 6 meses con resultados medibles y showback adoptado.
