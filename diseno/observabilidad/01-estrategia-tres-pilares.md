# 01 — Estrategia 3-Pillar

Ver [ADR-018](../../decisiones/ADR-018-stack-observabilidad.md).

## Stack

| Pilar | Herramienta | Backend |
|---|---|---|
| **Tracing** | OpenTelemetry SDK + AWS X-Ray + Tempo opcional | X-Ray |
| **Métricas** | OpenTelemetry + Prometheus | AWS Managed Prometheus (AMP) |
| **Logs** | OpenTelemetry log appender + Fluent Bit | CloudWatch Logs + S3 (cold) |
| **Visualización** | Grafana | AWS Managed Grafana (AMG) |
| **Alertas** | Alertmanager + EventBridge | PagerDuty/Slack |
| **APM** | OTel auto-instrumentation | Grafana / X-Ray |

## OpenTelemetry como denominador común

- SDK auto-instrumentation por lenguaje (Java, Node, Python).
- Export a OTel Collector (DaemonSet en EKS).
- Collector enruta: traces → X-Ray, metrics → AMP, logs → CW Logs.
- Vendor-neutral: posible cambiar backend sin tocar apps.

## Convenciones

| Elemento | Estándar |
|---|---|
| Trace IDs | W3C TraceContext (`traceparent`) |
| Logs | JSON estructurado, campos: `timestamp`, `level`, `service`, `traceId`, `spanId`, `userId`, `transactionId` |
| Métricas | Prometheus naming: `service_<verb>_<noun>_<unit>` |
| Tags | obligatorios: `service`, `env`, `version` |

## Métricas RED por servicio

- **Rate**: requests/s.
- **Errors**: 4xx, 5xx, exceptions.
- **Duration**: p50, p95, p99 latency.

## Métricas USE infra

- **Utilization**: CPU, mem, disk.
- **Saturation**: queue depth, thread pool.
- **Errors**: throttling, 5xx.

## Ingesta y retención

| Tipo | Caliente | Tibio | Frío |
|---|---|---|---|
| Logs aplicación | 7d CloudWatch | 30d S3 IA | 1 año S3 Glacier |
| Logs auditoría | 90d | 1 año | 7 años Object Lock |
| Métricas | 15 días alta resolución | 6 meses (downsample) | n/a |
| Traces | 7 días X-Ray | 30 días sampling | n/a |
