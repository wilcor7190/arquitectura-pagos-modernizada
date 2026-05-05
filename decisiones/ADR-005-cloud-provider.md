# ADR-005: Cloud Provider — AWS

- **Estado:** Aceptado
- **Fecha:** 2026-05-04
- **Decisores:** CTO, Tech Lead Cloud, Líder Plataforma, FinOps
- **Pilares Well-Architected impactados:** Operational Excellence, Cost Optimization, Sustainability, Security

## Contexto

Migrar el monolito a una nube pública. Equipo con skill medio-alto en AWS, requerimientos de IA generativa (Bedrock/Claude), necesidad de servicios maduros financieros y región local.

## Drivers

- Madurez de servicios (EKS, Aurora, MSK, KMS, Bedrock).
- Disponibilidad de región local (residencia de datos).
- Soporte ARM/Graviton (Cost + Sustainability).
- Skill del equipo.

## Opciones consideradas

1. **AWS** — más maduro, mejor IA, equipo skill.
2. **OCI** — más barato compute, ofertas DB favorables, menor ecosistema.
3. **Azure** — fuerte en empresas Microsoft, OpenAI integrado.
4. **Multi-cloud activo** — sin lock-in pero costo operativo alto.

## Decisión

**Elegimos AWS** como cloud primario con landing zone Control Tower y mitigación de lock-in vía contenedores, Terraform y observabilidad open (OTel).

## Consecuencias

### Positivas
- Servicios financieros listos: Aurora, MSK, Bedrock, KMS, GuardDuty.
- Graviton para sustainability y costo.
- Roadmap IA con Bedrock + Claude.

### Negativas / Trade-offs
- Lock-in en servicios diferenciadores (mitigado en aplicación).
- Costo data egress.

## Comparación

| Criterio | AWS | OCI | Azure |
|---|---|---|---|
| Skill equipo | Alto | Bajo | Medio |
| Costo compute | Medio | Bajo | Medio |
| IA generativa | Bedrock | Limitado | OpenAI |
| Madurez servicios | Muy alta | Media | Alta |
| Sustentabilidad | Graviton | Limitado | Sí |

## Validación

- Costo cloud ≤ $100k/mes en run-rate post-migración.
- 50% workloads en Graviton a 18 meses.

## Referencias
- AWS Well-Architected Framework.
- Gartner Cloud IaaS MQ.
