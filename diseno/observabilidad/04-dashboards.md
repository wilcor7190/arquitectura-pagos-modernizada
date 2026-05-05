# 04 — Dashboards (Grafana)

## Catálogo

| Dashboard | Audiencia | Métricas clave |
|---|---|---|
| **Executive Overview** | C-level | disponibilidad, TPS, latencia E2E, costo día |
| **Payments SRE** | SRE Pagos | RED por endpoint, error budget, saga state |
| **Recaudos SRE** | SRE Recaudos | RED, conciliación lag |
| **Platform Health** | Plataforma | EKS, Karpenter, MSK, Aurora, Redis |
| **Security** | SecOps | WAF, GuardDuty, Inspector, fallos auth |
| **Cost / FinOps** | FinOps + squads | $/día por squad, anomalías, savings |
| **Saga Visualizer** | Producto + soporte | distribución estados Transaction |
| **Legacy ACL** | SRE | éxito/error vs OSB, latencias por op |
| **Customer Journey** | Producto | tasa éxito por flujo (P2P/P2B/recaudo) |
| **DR Drill** | BCP | Aurora replica lag, MSK MirrorMaker, RTO drill |

## Convenciones de paneles

- Filas por servicio.
- Variables: `env`, `service`, `region`, `version`.
- Anotaciones automáticas: deploys (desde ArgoCD), incidentes (PagerDuty).
- Links a runbooks y a logs filtrados.

## Métricas de negocio en Grafana

| KPI | Fuente | Visualización |
|---|---|---|
| Tx/min por tipo (P2P/P2B/recaudo) | Prometheus | timeseries |
| Tasa éxito por canal | Prometheus + tags | pie + timeseries |
| Score fraude promedio | Prometheus | gauge |
| Latencia E2E p99 | OTel histogram | heatmap |
| Conciliación T+0 lag | Prometheus | timeseries |

## Dashboards as Code

- JSON versionado en repo `gitops-config/grafana/`.
- Provisioned automáticamente a AMG vía sidecar.
- Cambios via PR.
