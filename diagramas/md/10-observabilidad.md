# Diagrama 10 — Arquitectura de Observabilidad

```mermaid
flowchart LR
    subgraph Apps["Microservicios EKS"]
        APP[App + OTel SDK<br/>auto-instrumentation]
    end
    subgraph Sidecars["DaemonSet"]
        FB[Fluent Bit]
        OTC[OTel Collector]
    end
    subgraph Backends["AWS Managed"]
        XR[AWS X-Ray]
        AMP[AWS Managed<br/>Prometheus]
        CWL[CloudWatch Logs]
        S3L[(S3 logs cold)]
    end
    subgraph UI["Visualización"]
        AMG[AWS Managed Grafana]
    end
    subgraph Alert["Alerting"]
        AM[Alertmanager]
        EB[EventBridge]
        PD[PagerDuty]
        SL[Slack]
    end

    APP -->|traces| OTC --> XR
    APP -->|metrics| OTC --> AMP
    APP -->|logs JSON| FB --> CWL
    CWL -->|export 30d| S3L
    AMP --> AMG
    XR --> AMG
    CWL --> AMG
    AMP -->|alerts| AM --> PD
    AM --> SL
    EB --> PD
```

## Métricas RED implementadas

```promql
# Rate
sum(rate(http_server_requests_total{service="payments"}[5m]))
# Errors
sum(rate(http_server_requests_total{service="payments",status=~"5.."}[5m]))
# Duration p99
histogram_quantile(0.99, sum(rate(http_server_request_duration_seconds_bucket{service="payments"}[5m])) by (le))
```

## SLO query example (success rate 30d)

```promql
1 - (
  sum(increase(http_server_requests_total{service="payments",status=~"5.."}[30d]))
  /
  sum(increase(http_server_requests_total{service="payments"}[30d]))
)
```

## Componentes del Collector

- Receivers: OTLP gRPC/HTTP, Prometheus scrape, FluentForward.
- Processors: batch, memory_limiter, attributes (PII redaction).
- Exporters: awsxray, prometheusremotewrite (AMP), awscloudwatchlogs.
