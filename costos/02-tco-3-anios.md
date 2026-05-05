# 02 — TCO 3 Años

Comparativa **AWS modernizado** vs **legacy actual**.

## Legacy actual (anual)

| Concepto | USD/año |
|---|---|
| Licencias Oracle EE + RAC + OEM | $1,400,000 |
| Licencias OSB + WebLogic | $480,000 |
| Hardware on-prem (refresh prorrateado) | $350,000 |
| DC, energía, refrigeración | $260,000 |
| Soporte fabricante extendido | $280,000 |
| Personal SRE/DBA dedicado (8 FTE) | $720,000 |
| Auditoría/compliance (esfuerzo manual) | $180,000 |
| Time-to-market (oportunidad perdida) | $400,000 |
| **TOTAL/año** | **$4,070,000** |

A 3 años: **~$12.2M** + crecimiento 8% anual.

## AWS modernizado (anual)

| Año | Run cloud (mes × 12) | Migración / consultoría | Capacitación | TOTAL año |
|---|---|---|---|---|
| Año 1 | $50k × 12 = $600k | $700k (Strangler Fig fase 1+2) | $200k | **$1.5M** |
| Año 2 | $70k × 12 = $840k | $400k (fase 3) | $100k | **$1.34M** |
| Año 3 | $80k × 12 = $960k | $100k (cierre) | $50k | **$1.11M** |

A 3 años: **~$3.95M**

## Comparativa 3 años

| Métrica | Legacy | AWS Mod |
|---|---|---|
| TCO 3 años | ~$12.2M | ~$3.95M |
| Ahorro acumulado | — | **~$8.25M (-67%)** |
| Costo/tx (run) | ~$0.0019 | $0.00037 |
| Disponibilidad | 99.5% | 99.95% |
| TTM canales | 6-9 meses | < 6 semanas |

## Curva de inversión

```
Año 0  → -$700k (migración inicial, ola 1)
Año 1  → -$1.5M (run + ola 2 + capacitación)
Año 2  → -$1.34M (run + cierre Strangler)
Año 3  → -$1.11M (solo run, optimizado)
       ─────────
Total 3 años: $3.95M

Punto de equilibrio: ~16 meses (ahorro vs legacy compensa migración)
```

## Sensibilidad

| Variable | Δ | Impacto en run cloud |
|---|---|---|
| TPS x2 | +100% carga | +35% costo (+$28k/mes) |
| Cancelar Spot | -70% Spot | +$15k/mes |
| Sin SP/RI | -25%/-45% descuento | +$22k/mes |
| Sin Graviton | x86 puro | +$8k/mes |
| Egress x2 | +8 TB/mes | +$2k/mes |

## Drivers de ahorro

- **70% por eliminación de licencias Oracle/WebLogic**.
- **15% por automatización (DBA + SRE)**.
- **10% por right-sizing + Spot + Graviton**.
- **5% por reducción de DC físico**.
