# 01 — Estrategia Strangler Fig

## Principio

No hay big-bang. La nueva plataforma intercepta tráfico gradualmente; el monolito se "estrangula" capacidad por capacidad. Ver [ADR-011](../../decisiones/ADR-011-migracion-legacy.md).

## Mecanismo

```
[Cliente] → [API Gateway / Façade] → [Routing por feature flag]
                                       ├── nuevo microservicio (canary %)
                                       └── legacy OSB/Monolito (resto)
```

- **Façade** (API Gateway) decide ruta por header, claim o feature flag.
- **Comparison shadow**: por un período, request va a ambos y se comparan respuestas (offline).
- **Cutover progresivo**: 1% → 10% → 50% → 100%.
- **Rollback** instantáneo via flag.

## Olas de migración

### Ola 1 (mes 0-6): Capacidades de bajo riesgo
- Notificaciones (write-mostly)
- Catálogo (read-mostly)
- Channel-BFF para canales nuevos
- Auth/identidad (paralelo con legacy)

### Ola 2 (mes 6-14): Capacidades transaccionales
- Recaudos (P2G primero)
- Anti-Fraud (sustituye reglas internas legacy)
- Customer 360 (derivado por CDC)

### Ola 3 (mes 14-24): Core de pagos
- Payments (P2P → P2B → resto)
- Ledger
- Settlement / Reconciliation T+0
- Decommission progresivo de OSB y módulos del monolito

### Cierre (mes 24+)
- Oracle queda solo como fuente de verdad para cuentas (mainframe boundary).
- OSB apagado.
- Monolito reducido a stub o eliminado.

## Patrones aplicados

| Patrón | Uso |
|---|---|
| **API Gateway / Façade** | enrutamiento progresivo |
| **ACL** | aislar modelo legacy |
| **CDC (Debezium)** | mantener proyecciones modernas sin tocar legacy |
| **Strangler Fig** | reemplazo gradual |
| **Branch by Abstraction** | en código del monolito durante transición |
| **Event Interception** | tomar eventos legacy como input |

## Riesgos y mitigaciones

| Riesgo | Mitigación |
|---|---|
| Drift de comportamiento | shadow comparison + tests de paridad |
| Doble fuente de verdad | un solo writer por dato; CDC unidireccional |
| Performance degradado durante coexistencia | feature flags + monitoreo p99 |
| Resistencia organizacional | comms ejecutivo, OKRs alineados, quick wins |
