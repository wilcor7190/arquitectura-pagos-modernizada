# Fase 1 — Análisis de Negocio y Diagnóstico

Diagnóstico del estado actual de la plataforma de pagos y recaudos, identificación de drivers, restricciones, KPIs objetivo y casos de uso críticos.

## Contenido

| # | Documento | Propósito |
|---|---|---|
| 01 | [01-contexto-negocio.md](./01-contexto-negocio.md) | Contexto de negocio, stakeholders y volumetría |
| 02 | [02-diagnostico-legacy.md](./02-diagnostico-legacy.md) | Problemas cuantificados del monolito actual |
| 03 | [03-drivers-restricciones.md](./03-drivers-restricciones.md) | Drivers arquitectónicos y restricciones |
| 04 | [04-kpis-objetivo.md](./04-kpis-objetivo.md) | RTO, RPO, TPS, latencias, disponibilidad |
| 05 | [05-casos-uso-criticos.md](./05-casos-uso-criticos.md) | Casos de uso priorizados |

## Resumen ejecutivo del análisis

- Plataforma core de pagos sirve ~7M transacciones/día con picos de 500 TPS.
- Monolito Java + Oracle con OSB/SOAP/BPEL: deploys de 4-6 semanas, MTTR > 4 horas.
- Disponibilidad observada 99.5% (objetivo 99.95%).
- Time-to-market para canales digitales nuevos: 6-9 meses.
- Costos de licenciamiento Oracle/OSB representan >40% del OPEX de plataforma.
