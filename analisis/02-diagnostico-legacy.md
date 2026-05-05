# 02 — Diagnóstico del Legacy

## Stack actual

| Capa | Tecnología | Edad | Estado |
|---|---|---|---|
| Front canales | JSF + Struts | 12 años | Obsoleto |
| Integración | Oracle Service Bus 11g + BPEL | 11 años | Soporte extendido |
| Backend | Monolito Java EE 6 (WebLogic) | 11 años | EOL próximo |
| Persistencia | Oracle 12c RAC | 9 años | Licenciamiento alto |
| Mensajería | Oracle AQ + JMS | 11 años | Acoplado a DB |
| Batch | Pro*C + PL/SQL + cron | 14 años | No observabilidad |

## Problemas cuantificados

| Problema | Métrica observada | Impacto |
|---|---|---|
| Deploys lentos | 4-6 semanas/release, ventana 8h | Time-to-market alto |
| Acoplamiento | 1 cambio toca en promedio 7 módulos | Riesgo regresión |
| Escalabilidad | Vertical only, ceiling 600 TPS | Saturación picos |
| Disponibilidad real | 99.5% (43h caída/año) | Multas SLA, churn |
| MTTR | 4h 20min promedio | Pérdida operativa |
| Observabilidad | Logs en archivos, sin correlación | Diagnóstico tardío |
| Pruebas | Cobertura 38%, manuales | Defectos en producción |
| Onboarding nuevo dev | 6-8 semanas | Productividad baja |
| Costo Oracle + OSB | ~$2.4M/año licencias | OPEX elevado |
| Vulnerabilidades | 87 CVEs sin parche (Java 6, WLS) | Riesgo regulatorio |

## Pain points por dominio

### Pagos
- Lock contention en tabla `TRANSACCIONES` durante picos (>800 ms wait).
- BPEL workflows opacos, no idempotencia garantizada.
- Reintentos manuales tras fallo de red.

### Recaudos
- Catálogo de convenios duplicado en 3 esquemas Oracle.
- Conciliación T+1 manual (4 personas dedicadas).

### Canales digitales
- 6-9 meses para integrar un canal nuevo (todo pasa por OSB).
- BFF inexistente: cada canal consume servicios SOAP heterogéneos.

### Operación
- Rollback exige restore de DB (1-3 horas).
- Sin tracing distribuido: troubleshooting por correlación de logs en 4 servidores.

## Deuda técnica clasificada

| Categoría | Severidad | Esfuerzo remediación |
|---|---|---|
| Java 6 + WLS EOL | Crítica | L (reescritura) |
| Oracle EE licencias | Alta | M (migrar a Aurora) |
| OSB sin observabilidad | Alta | M (reemplazo gradual) |
| BPEL sin tests | Alta | L (reimplementar) |
| Sin CI/CD real | Media | M (montar pipeline) |
| Sin secret management | Crítica | S (Vault/Secrets Manager) |
| Logs sin centralizar | Media | S (agregador) |
