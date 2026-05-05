# Vulnerabilidades — Dominio: Supply Chain

| ID | Hallazgo | Severidad | CVSS | Esfuerzo | Estado |
|---|---|---|---|---|---|
| SC-01 | Imágenes sin firmar (cosign no enforced) | Alta | 7.3 | S | Identificada |
| SC-02 | Dependencias con CVE Critical sin parche > 30d | Alta | 7.6 | M | Identificada |
| SC-03 | Sin SBOM en algunas imágenes | Media | 5.5 | S | Identificada |
| SC-04 | Imágenes base con `:latest` | Media | 5.0 | S | Identificada |
| SC-05 | Secrets en variables de entorno por defecto | Baja | 3.8 | S | Identificada |

## SC-01 — Imágenes no firmadas

- **Descripción**: Admission no exige cosign signature.
- **Impacto**: Atacante con push a ECR puede inyectar imágenes maliciosas.
- **Mitigación**: cosign + sigstore + Kyverno policy `verifyImages` con KMS-backed key.
- **Pilar WA**: Security.

## SC-02 — CVE Critical sin parche

- **Descripción**: Renovate detecta pero PRs no son priorizados.
- **Impacto**: Vulnerabilidades explotables por largo tiempo.
- **Mitigación**: SLA: critical en 24h, high en 7d. KEV priorizadas. Auto-merge para parches minor con tests verdes.
- **Pilar WA**: Security, Operational Excellence.

## SC-03 — SBOM faltante

- **Descripción**: Pipeline no genera SBOM en todas las imágenes.
- **Impacto**: Difícil responder rápido a 0-days.
- **Mitigación**: Syft en cada build, almacenado junto a la imagen. Auditoría retroactiva mensual.
- **Pilar WA**: Security.

## SC-04 — Imágenes :latest

- **Descripción**: Algunos Dockerfile referencian `FROM eclipse-temurin:latest`.
- **Impacto**: Builds no reproducibles, riesgo de imagen comprometida.
- **Mitigación**: Pin por digest `@sha256:...`. Renovate bumpea digest.
- **Pilar WA**: Security, Reliability.

## SC-05 — Secrets en env vars

- **Descripción**: Algunas charts pasan secret vía `env`.
- **Impacto**: Secrets visibles en `kubectl describe`.
- **Mitigación**: Montar como files via volumes; usar External Secrets Operator + IRSA.
- **Pilar WA**: Security.
