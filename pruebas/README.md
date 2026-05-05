# Pruebas — Payments Service

Suite completa de pruebas del API del POC de pagos (`caso-practico/`). Pensada para:

1. **Sustentación en vivo** — flujo demo encadenado que cuenta una historia end-to-end (carpeta 7).
2. **Smoke test post-deploy** — verificar que un entorno responde correctamente.
3. **Regresión rápida** — `newman` corre las ~30 pruebas en ~15 segundos.

## Contenido

```
pruebas/
├── README.md                                       # este archivo
├── postman/
│   ├── payments-service.postman_collection.json    # 30 requests en 8 carpetas
│   └── payments-service.postman_environment.json   # baseUrl + variables dinámicas
└── newman/
    └── ejecutar.md                                  # cómo correrlo headless desde CLI
```

## Estructura de la colección Postman

| # | Carpeta | Requests | Qué valida |
|---|---|---:|---|
| 0 | Salud y Documentación | 4 | `/actuator/health`, Swagger UI, OpenAPI spec, métricas Prometheus |
| 1 | Crear — Happy Path (201) | 5 | COP típica, USD boundary mínimo, EUR boundary máximo, X-Correlation-Id, MXN |
| 2 | Validaciones — Bad Request (400) | 10 | Header faltante, account format, amount range, currency no soportada, errores múltiples |
| 3 | Reglas de Dominio (422) | 1 | source = destination |
| 4 | Idempotencia (201/200/409) | 3 | Mismo key+body=200 · Mismo key+body distinto=409 |
| 5 | Consultar por ID (200/404/400) | 3 | UUID válido, UUID inexistente, UUID mal formado |
| 6 | Listar con filtros (200/400) | 6 | Default, status, rango fechas, paginación, size>100, combinados |
| 7 | **Demo Flow (sustentación)** | 5 | Crear → Consultar → Idempotente → Conflicto → Listar |

**Total: 37 requests con ~80 assertions automáticos (validación de status code, headers, body y campos).**

## Pre-requisito: el servicio corriendo

```powershell
cd ..\caso-practico
docker compose up -d --build
# Esperar ~60 segundos
```

Verifica: http://localhost:8080/actuator/health debe responder `{"status":"UP"}`.

## Cómo importar en Postman

1. Abre Postman → **Import** (botón arriba a la izquierda).
2. Arrastra los **dos archivos**: `payments-service.postman_collection.json` y `payments-service.postman_environment.json`.
3. Arriba a la derecha, **selecciona el environment** "Local (Docker Compose)" del dropdown.
4. Listo. Ya puedes:
   - Correr requests individuales.
   - Correr una carpeta entera con clic derecho → **Run folder**.
   - Correr toda la colección con clic derecho en la colección → **Run collection**.

## Cómo usar la carpeta "7. Demo Flow" en sustentación

Esta carpeta es la **estrella para presentar al panel**. Cuenta una historia completa en 5 pasos encadenados que demuestran las 4 capacidades clave del servicio: creación, consulta, idempotencia y consistencia.

**Recomendación:** ten Swagger UI abierto en una pestaña, los logs (`docker compose logs -f payments-service`) en otra terminal, y Postman con esta carpeta lista. Ejecuta los pasos uno por uno explicando qué pasa.

| Paso | Request | Qué demostrar |
|---|---|---|
| 1 | Crear (201) | "Genero un Idempotency-Key fresco, envío la transacción, recibo 201 con el `id`. Mira los logs: validación → persistencia → outbox." |
| 2 | Consultar (200) | "El `id` que me devolvió el paso 1 lo paso al GET — recupera el mismo registro." |
| 3 | Idempotente (200, mismo id) | "Reenvío el MISMO request (network retry, doble click del usuario...). El servicio devuelve 200 con el MISMO id, no duplica. **Esto previene cobros dobles.**" |
| 4 | Conflictivo (409) | "Si llega el mismo key con un body DIFERENTE — eso es un bug del cliente, no un retry. El servicio rechaza con 409 Conflict y RFC 7807." |
| 5 | Listar (200) | "Y la transacción aparece en el listado filtrado por status=CREATED. Cierre del flujo." |

El test de cada paso valida automáticamente el status code y el `id` correlacionado, así que si el panel pregunta "¿cómo sabes que funcionó?" → muestras los assertions verdes en la pestaña Tests de Postman.

## Cómo correr la colección entera (37 requests)

### Desde Postman UI

Clic derecho en la colección → **Run collection** → Marca todas las carpetas → **Run**. Verás en vivo qué assertions pasan y cuáles fallan.

### Desde la línea de comandos (Newman)

Ver [`newman/ejecutar.md`](newman/ejecutar.md). En resumen:

```powershell
npx newman run pruebas/postman/payments-service.postman_collection.json `
                -e pruebas/postman/payments-service.postman_environment.json `
                --reporters cli,html `
                --reporter-html-export reporte.html
```

## Nota sobre el orden de ejecución

- **Carpetas 0–6**: cada request es independiente. Puedes correr cualquiera en cualquier orden.
- **Carpeta 4 (Idempotencia)**: los 3 requests deben correrse **en orden** (1 → 2 → 3) porque comparten la `demoIdempKey` que se setea en el primero.
- **Carpeta 5 (Consultar por ID)**: el primer request usa `{{demoTxId}}` que se llena en la carpeta 4 o 7. Si la corres aislada, te dirá "demoTxId vacío".
- **Carpeta 7 (Demo Flow)**: los 5 requests son secuenciales por diseño. Corre la carpeta completa, no requests sueltos.

Si corres la colección completa con **Run collection**, el orden de las carpetas garantiza que las dependencias se resuelven correctamente.

## Variables de la colección

| Variable | Tipo | Cuándo se llena |
|---|---|---|
| `baseUrl` | manual | Editable en environment. Default: `http://localhost:8080`. |
| `demoTxId` | dinámica | Se llena con el `id` del POST en carpetas 4 y 7. |
| `demoIdempKey` | dinámica | Se llena con un Idempotency-Key generado en pre-request (carpetas 4 y 7). |

## Si algo falla

| Síntoma | Causa probable | Fix |
|---|---|---|
| Todos los requests dan timeout | El servicio no está arriba | `cd caso-practico && docker compose ps` — los 4 contenedores deben estar `Up (healthy)` |
| Health da 503 | Kafka/Postgres aún levantando | Espera 30s más, valida con `docker compose logs -f payments-service` |
| Idempotencia da 201 en el paso 2 | Redis fue reiniciado entre requests | Re-ejecuta toda la carpeta 4 desde el paso 1 |
| Demo flow paso 5 no encuentra la transacción | El listado paginado no la trajo | Aumenta `size=50` (ya viene así por defecto en este request) o filtra por fecha del día |

## Audiencias

- **CTO / Tech Lead**: corre la carpeta 7 (demo) — 60 segundos para ver el flujo completo.
- **Arquitecto / Reviewer**: corre la colección entera con Run collection — 15 segundos, 37 assertions verdes = API contract validado.
- **SRE**: corre carpeta 0 (Salud) en pre-deploy + carpeta 1 (smoke test) en post-deploy.
- **QA**: carpeta 2 + 3 cubren todos los flujos de error documentados con códigos RFC 7807.
