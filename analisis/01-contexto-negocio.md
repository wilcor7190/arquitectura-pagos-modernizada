# 01 — Contexto de Negocio

## Negocio

Entidad financiera que opera procesamiento de **pagos** (P2P, P2B, P2G) y **recaudos** (servicios públicos, impuestos, facturas) para banca minorista, empresarial y digital. La plataforma es el corazón transaccional: cualquier indisponibilidad afecta directamente ingresos y reputación.

## Stakeholders

| Rol | Interés principal |
|---|---|
| Cliente final | Disponibilidad 24/7, latencia baja, notificación inmediata |
| Comercios | Conciliación, reportes, APIs estables |
| Tesorería | Liquidación intradía, posición consolidada |
| Riesgo / Fraude | Score sub-segundo, reglas dinámicas |
| Operaciones | Observabilidad, MTTR < 30 min |
| Cumplimiento | Trazabilidad, auditoría inmutable, PCI-DSS, SOX |
| Negocio digital | Time-to-market < 6 semanas para nuevos canales |

## Volumetría actual

| Métrica | Valor |
|---|---|
| Transacciones/día | 7M (promedio) — 11M (pico mes) |
| TPS promedio | 80 |
| TPS pico (cierre quincenal) | 500 |
| Tamaño promedio transacción | 2 KB |
| Volumen Oracle | 18 TB activos + 70 TB históricos |
| Canales activos | 6 (web, móvil, ATM, IVR, sucursal, B2B) |
| APIs internas expuestas | 142 servicios SOAP en OSB |
| Integraciones externas | Visa, Mastercard, ACH local, 14 bancos plaza |

## Canales y SLAs comprometidos

| Canal | SLA disponibilidad | Latencia p99 actual |
|---|---|---|
| Móvil | 99.95% | 1.8 s |
| Web | 99.9% | 1.2 s |
| ATM | 99.99% | 800 ms |
| B2B (corporativo) | 99.9% | 2.5 s |
| IVR | 99.5% | 3.0 s |

## Marco regulatorio aplicable

- **PCI-DSS v4.0** (almacenamiento y transmisión de PAN).
- **SOX** (auditoría financiera).
- Regulación local SFC/Bancaria (residencia de datos, retención 7 años).
- **GDPR/Ley local de datos personales** para clientes UE/locales.
- **ISO 20022** para mensajería interbancaria (migración en curso desde MT).
