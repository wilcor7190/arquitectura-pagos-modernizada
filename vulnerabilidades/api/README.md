# Vulnerabilidades — Dominio: API

| ID | Hallazgo | Severidad | CVSS | Esfuerzo | Estado |
|---|---|---|---|---|---|
| API-01 | BOLA — autorización por objeto no validada | Crítica | 9.0 | M | Identificada |
| API-02 | Mass assignment posible en POST /payments | Alta | 7.6 | S | Identificada |
| API-03 | Falta de schema validation estricto en API GW | Media | 5.6 | S | Identificada |
| API-04 | Idempotency-Key opcional en POST /payments | Alta | 7.0 | S | Identificada |
| API-05 | Versionado deprecado sin Sunset header | Baja | 3.4 | S | Identificada |

## API-01 — BOLA (OWASP API1)

- **Descripción**: Endpoint `GET /v1/payments/{id}` no valida que `userId` del JWT == owner del payment.
- **Impacto**: Cliente A puede leer payments de Cliente B con id válido.
- **Mitigación**: Filter `@PreAuthorize("@authz.isOwner(#id, principal)")`. Tests de autorización en CI.
- **Pilar WA**: Security.

## API-02 — Mass Assignment (OWASP API6)

- **Descripción**: DTO acepta `status`, `fraudScore`, `id` directo del cliente.
- **Impacto**: Cliente puede setear estado AUTHORIZED.
- **Mitigación**: DTO de entrada explícito con solo campos permitidos (Jackson `@JsonView` o DTOs separados).
- **Pilar WA**: Security.

## API-03 — Sin schema validation en API GW

- **Descripción**: API Gateway no aplica request validation estricto contra OpenAPI.
- **Impacto**: Payloads maliciosos llegan al backend.
- **Mitigación**: `RequestValidator` ALL en API GW + reject 400 con detalle.
- **Pilar WA**: Security, Performance.

## API-04 — Idempotency opcional

- **Descripción**: Si cliente no envía `Idempotency-Key`, escritura sigue.
- **Impacto**: Doble cobro por reintento de red.
- **Mitigación**: Header obligatorio en escrituras; rechazar 400 si ausente. Documentar.
- **Pilar WA**: Reliability.

## API-05 — Sin Sunset header

- **Descripción**: Endpoints v1 marcados deprecados no envían `Sunset:`.
- **Impacto**: Partners no se enteran de deprecación.
- **Mitigación**: Middleware que añade headers `Deprecation: true` y `Sunset: <date>`.
- **Pilar WA**: Operational Excellence.
