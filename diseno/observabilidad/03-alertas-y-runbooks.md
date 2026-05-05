# 03 — Alertas y Runbooks

## Severidades

| Severidad | Definición | Respuesta |
|---|---|---|
| **P1** | Pérdida de servicio crítico (pagos down, fraude bypass) | Page 24/7, war room < 10 min |
| **P2** | Degradación significativa (p99 elevado, error rate 1-5%) | Page horario laboral, ticket |
| **P3** | Anomalía sin impacto cliente | Ticket, atender en sprint |
| **P4** | Informativo | Log a Slack, sin acción inmediata |

## Catálogo mínimo de alertas

| Alerta | Trigger | Severidad | Runbook |
|---|---|---|---|
| `payments-success-rate-below-slo` | < 99.95% por 5 min | P1 | RB-001 |
| `payments-p99-high` | > 600 ms por 10 min | P2 | RB-002 |
| `kafka-lag-high` | consumer lag > 30s | P2 | RB-003 |
| `aurora-cpu-high` | > 85% por 10 min | P2 | RB-004 |
| `aurora-replica-lag` | > 5s | P1 | RB-005 |
| `eks-node-not-ready` | 1+ node not ready | P2 | RB-006 |
| `pod-crashloop` | restarts > 3 en 10 min | P2 | RB-007 |
| `acl-legacy-error-rate` | > 5% por 5 min | P1 | RB-008 |
| `error-budget-burn-fast` | 14.4× burn 1h | P1 | RB-009 |
| `waf-blocked-spike` | > baseline x10 | P2 | RB-010 |
| `cost-anomaly` | gasto +20% día | P3 | RB-011 |
| `kms-key-not-rotated` | > 100 días | P3 | RB-012 |

## Estructura de runbook

```
RB-NNN: <título>
- Síntoma:
- Causa probable:
- Verificación (queries Prom, links Grafana):
- Mitigación inmediata:
- Investigación:
- Comunicación (stakeholders):
- Lecciones (tras post-mortem):
```

## Notificación

- **PagerDuty** integrado con Alertmanager.
- **Slack** para informativos y acuses.
- **EventBridge** rutea a Lambda para acciones automáticas (autoscaling pre-emptivo).

## Política de post-mortems

- Toda P1 → post-mortem en 5 días hábiles.
- Toda P2 prolongada → post-mortem opcional.
- Blameless culture.
- Action items con owner + fecha; revisión mensual.
