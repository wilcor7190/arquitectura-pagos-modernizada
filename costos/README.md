# Costos y FinOps

Estimación de costos AWS basada en supuestos explícitos, TCO 3 años y plan de optimización.

## Contenido

| # | Documento |
|---|---|
| 00 | [00-supuestos.md](./00-supuestos.md) — supuestos de carga y dimensionamiento |
| 01 | [01-estimacion-mensual.md](./01-estimacion-mensual.md) — desglose mensual |
| 02 | [02-tco-3-anios.md](./02-tco-3-anios.md) — TCO comparado vs legacy |
| 03 | [03-optimizaciones.md](./03-optimizaciones.md) — plan FinOps |

## Resumen

- Costo mensual estimado base: **~$78,000 USD/mes** (run-rate post-migración).
- Rango: **$70k–$95k/mes** según TPS y crecimiento.
- TCO 3 años: **~$2.85M USD** vs **~$5.4M USD** legacy actual → **ahorro ~47%**.
- Costo por transacción: **~$0.00036** (objetivo < $0.0008).
