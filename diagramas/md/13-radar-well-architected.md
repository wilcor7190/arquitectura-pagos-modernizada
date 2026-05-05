# Diagrama 13 — Radar Well-Architected

```mermaid
xychart-beta
    title "Well-Architected Scorecard — Plataforma Pagos Modernizada (0-5)"
    x-axis ["Op. Excellence", "Security", "Reliability", "Performance", "Cost", "Sustainability"]
    y-axis "Score" 0 --> 5
    bar [4, 4, 5, 4, 4, 3]
```

> **Nota sobre el render:** GitHub usa una versión de Mermaid que aún no soporta el tipo `radar`, por eso este scorecard se muestra como gráfico de barras (`xychart-beta`). En el archivo editable [`../drawio/13-radar-well-architected.drawio`](../drawio/13-radar-well-architected.drawio) está la versión radar tradicional para presentaciones.

## Detalle

| Pilar | Score | Brecha hacia 5 | Esfuerzo |
|---|---|---|---|
| Operational Excellence | 4 | Chaos productivo + runbooks probados | M |
| Security | 4 | Cerrar 4 Críticas + pen test | M |
| Reliability | 5 | (mantener) | continuo |
| Performance Efficiency | 4 | Carga continua + observabilidad cuellos | M |
| Cost Optimization | 4 | 6 meses ejecución FinOps | M |
| Sustainability | 3 | Métricas carbono + Graviton 70% + datos | M |

## Promedio actual: 4.0

## Promedio objetivo 12 meses: 4.5+
