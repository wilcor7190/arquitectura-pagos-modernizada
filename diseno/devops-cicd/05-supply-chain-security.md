# 05 — Supply Chain Security (SLSA)

## Objetivo

Cumplir nivel SLSA 3 (mínimo) para imágenes de microservicios productivos.

## Controles aplicados

| Etapa | Control |
|---|---|
| Source | branch protection + signed commits + 2-eye review |
| Build | runners aislados, builds reproducibles, imagen base fija |
| Provenance | SLSA provenance generada por GitLab CI |
| Artifacts | imágenes firmadas con cosign + KMS |
| Dependencias | SCA (OWASP DC + Snyk) + SBOM (Syft, formato SPDX) |
| Container | scan continuo (Trivy + ECR + Inspector) |
| Deploy | admission policy verifica firma (cosign-policy-controller) |

## Imágenes base

- Distroless o Wolfi (sin shell, sin paquetes innecesarios).
- Solo arquitecturas multi-arch oficiales (amd64 + arm64).
- Pinned por digest (`@sha256:...`) en Dockerfile.

## Política de admisión

- Kyverno o OPA Gatekeeper en EKS:
  - Imagen debe estar firmada por keyless cosign con identidad GitLab.
  - Imagen del registro corporativo (ECR) únicamente.
  - No `:latest` tags.
  - Resource limits obligatorios.
  - Non-root user.

## SBOM y vulnerabilidad

- SBOM SPDX generado en cada build, almacenado junto a la imagen.
- Vulnerability scan continuo (no solo en build).
- Dependabot / Renovate para bumps automáticos.
- KEV (Known Exploited Vulnerabilities) priorizados con SLA 24h.

## Secretos en supply chain

- TruffleHog / git-secrets en pre-commit + CI.
- Push protection en GitLab.
- Rotación automática secrets de larga vida (Secrets Manager).

## Auditoría

- CloudTrail captura cualquier change en ECR/Secrets/KMS.
- Logs de pipelines retenidos 1 año en S3 Object Lock.
- Reporte mensual a CISO.
