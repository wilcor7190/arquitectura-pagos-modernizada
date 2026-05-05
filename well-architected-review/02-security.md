# Pilar 2 — Security

## Score: 4 / 5

## Fortalezas

- Defense in depth: WAF + Shield + SG + NACL + mTLS + KMS + IRSA.
- Zero-trust con mTLS interno.
- KMS rotación 90d, S3 Object Lock para audit.
- SAST + SCA + container scan + cosign + SBOM en pipeline.
- Secrets Manager + External Secrets Operator (no static).
- Tokenización PAN planificada → reduce scope PCI.

## Hallazgos (referencia /vulnerabilidades)

- 4 Crítica: ID-01, ID-02, DAT-01, API-01.
- 12 Alta.
- 14 Media.
- 5 Baja.

## Top 5 prioridades

1. **DAT-01 — Tokenización del PAN** (Crítica). Esfuerzo M.
2. **ID-01 — IAM least-privilege** (Crítica). Esfuerzo M.
3. **ID-02 — MFA forzada SCP** (Crítica). Esfuerzo S.
4. **API-01 — BOLA fix + tests authz** (Crítica). Esfuerzo M.
5. **RT-02 — NetworkPolicy default-deny** (Alta). Esfuerzo S.

## Score 4 justificación

Arquitectura de seguridad sólida con quick wins claros. Para 5: cerrar las 4 críticas y ejecutar pen test independiente antes de cutover Ola 3.
