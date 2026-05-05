# ADR-015: CI/CD Tooling — GitLab CI + ArgoCD

- **Estado:** Aceptado
- **Fecha:** 2026-05-04
- **Decisores:** Líder Plataforma, Líder Seguridad
- **Pilares Well-Architected impactados:** Operational Excellence, Security

## Contexto

Necesitamos un CI robusto y un CD GitOps con segregación de funciones (SOX) y auditoría completa.

## Drivers

- Auditoría completa (SOX).
- Segregación deploy ≠ revisor.
- Multi-tenant (varios squads).
- Integraciones (security scans, SBOM, signing).

## Opciones consideradas

1. **GitLab CI + ArgoCD** — autohospedable, robusto.
2. **GitHub Actions + ArgoCD** — bueno si org está en GitHub.
3. **Jenkins + Spinnaker** — flexible pero alta carga operativa.
4. **AWS CodePipeline + CodeDeploy** — vendor lock-in.

## Decisión

**Elegimos GitLab CI + ArgoCD**. GitLab autohospedado satisface compliance, ArgoCD provee GitOps y rollback declarativo.

## Consecuencias

### Positivas
- Audit logs centralizados.
- Compliance SOX (segregación nativa).
- Ecosistema rico (security, registry, etc.).

### Negativas / Trade-offs
- GitLab self-hosted requiere ops.
- Curva de aprendizaje ArgoCD.

## Validación

- Deployment frequency diaria sostenida.
- 0 deploys sin firma o sin gates.

## Referencias
- ArgoCD docs.
