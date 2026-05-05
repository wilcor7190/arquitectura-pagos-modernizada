# API Examples — Payments Service

Base URL: `http://localhost:8080`

## 1. POST Happy Path (201 Created)

```bash
curl -X POST http://localhost:8080/v1/transactions \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: a1b2c3d4-e5f6-7890-abcd-ef1234567890" \
  -H "X-Correlation-Id: trace-001" \
  -d '{
    "sourceAccountId": "CO001122334455667788",
    "destinationAccountId": "CO009988776655443322",
    "amount": 1500.50,
    "currency": "COP"
  }'
```

Respuesta esperada: `201 Created` con headers `Location`, `X-Transaction-Id`, `X-Correlation-Id`.

## 2. POST Idempotente Repetido (200 OK)

Misma clave e identico body → devuelve la transaccion existente sin crear duplicado.

```bash
IDEM_KEY="a1b2c3d4-e5f6-7890-abcd-ef1234567890"
BODY='{"sourceAccountId":"CO001122334455667788","destinationAccountId":"CO009988776655443322","amount":1500.50,"currency":"COP"}'

# Primera llamada → 201
curl -X POST http://localhost:8080/v1/transactions \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: $IDEM_KEY" \
  -d "$BODY"

# Segunda llamada identica → 200 (sin crear nueva transaccion)
curl -X POST http://localhost:8080/v1/transactions \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: $IDEM_KEY" \
  -d "$BODY"
```

## 3. POST Idempotencia Conflictiva (409 Conflict)

Misma clave pero body diferente → detecta reutilizacion maliciosa.

```bash
IDEM_KEY="b2c3d4e5-f6a7-8901-bcde-f23456789012"

# Primera llamada: monto 100
curl -X POST http://localhost:8080/v1/transactions \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: $IDEM_KEY" \
  -d '{"sourceAccountId":"CO001122334455667788","destinationAccountId":"CO009988776655443322","amount":100.00,"currency":"USD"}'

# Segunda llamada: mismo key, monto diferente → 409
curl -X POST http://localhost:8080/v1/transactions \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: $IDEM_KEY" \
  -d '{"sourceAccountId":"CO001122334455667788","destinationAccountId":"CO009988776655443322","amount":999.00,"currency":"USD"}'
```

## 4. POST Validacion Fallida — Monto Negativo (400 Bad Request)

```bash
curl -X POST http://localhost:8080/v1/transactions \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: c3d4e5f6-a7b8-9012-cdef-345678901234" \
  -d '{"sourceAccountId":"CO001122334455667788","destinationAccountId":"CO009988776655443322","amount":-50.00,"currency":"COP"}'
```

Respuesta: `400 Bad Request` con `application/problem+json` y array `errors`.

## 5. POST Validacion Fallida — Moneda Invalida (400 Bad Request)

```bash
curl -X POST http://localhost:8080/v1/transactions \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: d4e5f6a7-b8c9-0123-defa-456789012345" \
  -d '{"sourceAccountId":"CO001122334455667788","destinationAccountId":"CO009988776655443322","amount":100.00,"currency":"GBP"}'
```

Respuesta: `400 Bad Request`. GBP no esta en la lista cerrada ISO 4217.

## 6. GET por ID Existente (200 OK)

```bash
# Reemplazar {id} con el UUID retornado en el POST
curl http://localhost:8080/v1/transactions/550e8400-e29b-41d4-a716-446655440000
```

## 7. GET por ID Inexistente (404 Not Found)

```bash
curl http://localhost:8080/v1/transactions/00000000-0000-0000-0000-000000000000
```

Respuesta: `404 Not Found` con Problem Details.

## 8. Listar con Filtros y Paginacion (200 OK)

```bash
# Listar transacciones CREATED del mes de mayo 2026
curl "http://localhost:8080/v1/transactions?status=CREATED&from=2026-05-01&to=2026-05-31&page=0&size=20"
```

Respuesta: `PagedResponse` con `content[]`, `page`, `size`, `totalElements`, `totalPages`.
