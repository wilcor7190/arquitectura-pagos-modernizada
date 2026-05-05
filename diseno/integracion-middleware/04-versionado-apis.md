# 04 — Versionado de APIs

Ver [ADR-012](../../decisiones/ADR-012-versionado-apis.md).

## Política

| Tipo | Estrategia |
|---|---|
| REST públicas | URL versioning `/v1/payments`, `/v2/payments` |
| REST internas (gRPC) | Proto schema evolution con backward compatibility |
| Eventos Kafka | Avro + Schema Registry, evolución backward compatible |

## Reglas de cambio

- **Cambios backward compatible**: agregar campos opcionales, nuevos endpoints.
- **Cambios breaking**: nueva versión `/v2`. Soporte mínimo dual durante 12 meses.
- **Deprecation**: header `Sunset:` y comunicación 6 meses antes.

## Convenciones

- OpenAPI 3.1 publicado en developer portal interno.
- Cambios revisados por Architecture Review Board.
- Diff automático en PR (openapi-diff).
- Contracts compartidos como packages (Maven/NPM).

## Compatibilidad de eventos

| Cambio | Compatibilidad | Acción |
|---|---|---|
| Add field optional | backward | OK sin coordinar |
| Remove field | breaking | Major version + soporte dual |
| Rename field | breaking | Major + alias temporal |
| Cambio de tipo | breaking | Major + DLQ contingencia |

## Lifecycle

```
v1 (Active) ──► v1+v2 (Dual, 12 meses) ──► v1 deprecated ──► v1 retired
```

## Ejemplo URL versioning

```
POST /v1/payments       # estable
POST /v2/payments       # nueva con structured payment_method
GET  /v1/payments/{id}  # 200 con Sunset header
```
