# 03 — Drivers Arquitectónicos y Restricciones

## Drivers de negocio

| ID | Driver | Métrica objetivo | Pilar WA |
|---|---|---|---|
| DN-01 | Reducir time-to-market de canales nuevos | < 6 semanas | Operational Excellence |
| DN-02 | Soportar crecimiento 3x en 24 meses | 1500 TPS pico | Performance Efficiency |
| DN-03 | Disponibilidad bancaria | ≥ 99.95% (4.4h/año) | Reliability |
| DN-04 | Reducir costos de licenciamiento | -40% OPEX | Cost Optimization |
| DN-05 | Habilitar productos data-driven | KPIs en < 5 min | Performance Efficiency |
| DN-06 | Integración con fintechs / open banking | APIs públicas seguras | Security |

## Drivers técnicos

| ID | Driver | Métrica objetivo | Pilar WA |
|---|---|---|---|
| DT-01 | Despliegues independientes por dominio | < 30 min, 0 downtime | Operational Excellence |
| DT-02 | Recuperación ante falla regional | RTO < 30 min, RPO < 5 min | Reliability |
| DT-03 | Trazabilidad end-to-end | 100% transacciones con traceId | Operational Excellence |
| DT-04 | Cifrado end-to-end | TLS 1.3 + KMS rotación 90d | Security |
| DT-05 | Auto-scaling horizontal | < 60s warm-up | Performance Efficiency |
| DT-06 | Eficiencia energética | Right-sizing + Spot 30% | Sustainability |

## Restricciones

### Regulatorias
- Datos de clientes deben permanecer en región local (residencia).
- Logs de auditoría inmutables 7 años.
- PCI-DSS v4.0 obligatorio para PAN, CVV, expiración.
- SOX: segregación de funciones en pipelines productivos.

### Organizacionales
- Equipo actual 80 ingenieros, 70% Java, 20% PL/SQL, 10% otros.
- Plan de upskilling cloud/Kubernetes financiado (12 meses).
- Convivencia obligatoria con legacy mínimo 24 meses (Strangler Fig).

### Técnicas
- Core bancario (cuentas, saldos) permanece en mainframe/Oracle: la nueva plataforma orquesta, no reemplaza.
- Canales móviles existentes no pueden romper (compatibilidad backward).
- Conexión on-prem ↔ cloud por DirectConnect/VPN redundante.

### Financieras
- CAPEX inicial limitado: preferir consumo (PAYG) en cloud.
- Presupuesto anual cloud objetivo: ~$1.5M (run-rate).

## Atributos de calidad priorizados (ATAM)

| Atributo | Prioridad | Justificación |
|---|---|---|
| Disponibilidad | Alta-Alta | Core de ingresos transaccionales |
| Seguridad | Alta-Alta | Regulatorio + reputacional |
| Performance | Alta-Media | Picos predecibles |
| Escalabilidad | Alta-Media | Crecimiento 3x |
| Mantenibilidad | Alta-Media | TTM y costo de cambio |
| Costo | Media-Alta | Reducir vs legacy |
| Observabilidad | Alta-Alta | MTTR objetivo < 30 min |
| Sostenibilidad | Media-Media | Compromiso ESG corporativo |
