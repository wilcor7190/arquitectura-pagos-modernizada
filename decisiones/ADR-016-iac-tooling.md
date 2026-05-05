# ADR-016: IaC Tooling — Terraform + Helm

- **Estado:** Aceptado
- **Fecha:** 2026-05-04
- **Decisores:** Líder Plataforma
- **Pilares Well-Architected impactados:** Operational Excellence, Reliability

## Contexto

Provisioning multi-cuenta y multi-ambiente debe ser declarativo, reproducible, auditable.

## Opciones consideradas

1. **Terraform + Helm** — multi-cloud, ecosistema, OPA/checkov.
2. **AWS CDK** — código, lock-in.
3. **Pulumi** — código, multi-cloud, comunidad menor.
4. **CloudFormation** — solo AWS, declarativo nativo.

## Decisión

**Terraform** para infra AWS + **Helm** para apps en Kubernetes.

## Consecuencias

### Positivas
- Multi-cloud reduce lock-in.
- Comunidad enorme, módulos públicos.
- Helm charts portables.

### Negativas / Trade-offs
- Drift entre código y consola si alguien hace cambios manuales (mitigado por Config + drift detection nightly).

## Validación
- 100% recursos AWS gestionados por Terraform.
- 0 drift sostenido > 24h.

## Referencias
- Terraform best practices.
