# 02 — Patrón MCP (Model Context Protocol)

Ver [ADR-014](../../decisiones/ADR-014-patron-mcp.md).

## Qué es

MCP (Model Context Protocol) estandariza cómo un LLM accede a herramientas, recursos y prompts del sistema, mediante un servidor MCP que expone capacidades de manera segura.

## Componentes

```
[Cliente IA / Asistente]
        │ MCP (stdio o HTTP+SSE)
        ▼
[MCP Server: pagos-mcp]
        │ herramientas / recursos
        ├─► query_transaction(id)
        ├─► search_runbook(text)
        ├─► get_metric(name, range)
        ├─► open_incident(...)
        └─► (otras tools acotadas)
```

## Tools expuestas

| Tool | Permisos | Auditoría |
|---|---|---|
| `query_transaction` | read-only Aurora vía service account | log con traceId |
| `search_runbook` | read-only OpenSearch | log |
| `get_metric` | read-only Prometheus/Grafana | log |
| `summarize_incident` | read-only logs S3 | log |
| `open_incident` | write a PagerDuty (con human-in-loop) | log + approval |

## Reglas de seguridad

- **Tool allowlist** explícita por usuario/rol.
- **Sin acceso a escritura financiera** (no debit, no transfer).
- **Human-in-the-loop** para acciones que generan side-effects.
- **Audit log inmutable** (S3 Object Lock).
- **Rate limit** por usuario y por tool.
- **Sandboxing** del servidor MCP (contenedor con read-only FS).
- **Secretos** nunca expuestos al modelo.

## Ventajas

- Protocolo abierto → integrable con múltiples clientes (IDE, asistentes).
- Catálogo único de herramientas seguras.
- Reuso entre casos de uso (IA-04, IA-06).

## Implementación

- Servidor MCP en Python (FastAPI) o TypeScript (oficial SDK).
- Despliegue en EKS, IRSA con permisos mínimos.
- Schema de tools versionado.
- Tests de prompt-injection en CI.
