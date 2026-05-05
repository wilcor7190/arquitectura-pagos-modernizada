# Vulnerabilidades — Dominio: Identidad

| ID | Hallazgo | Severidad | CVSS | Esfuerzo | Estado |
|---|---|---|---|---|---|
| ID-01 | IAM roles con `*` en acciones (over-privileged) | Crítica | 9.1 | M | Identificada |
| ID-02 | Falta MFA forzada para roles administrativos | Crítica | 8.8 | S | Identificada |
| ID-03 | Tokens JWT sin rotación de signing key | Alta | 7.4 | M | Identificada |
| ID-04 | Cuentas humanas con access keys de larga vida | Alta | 7.0 | S | Identificada |
| ID-05 | OIDC tokens sin audience binding por servicio | Media | 5.5 | M | Identificada |

## ID-01 — IAM over-privileged

- **Descripción**: Roles iniciales con `s3:*` o `dynamodb:*` global. No least privilege.
- **Impacto**: Si pod compromete IRSA, atacante accede más recursos.
- **Mitigación**: Refinar policies por recurso ARN + condiciones (sourceVpc, KmsKey). Usar IAM Access Analyzer.
- **Pilar WA**: Security.

## ID-02 — MFA no forzada

- **Descripción**: SCP no exige MFA para `sts:AssumeRole` admin.
- **Impacto**: Compromiso de credenciales = acceso completo.
- **Mitigación**: SCP `Condition: aws:MultiFactorAuthPresent: true` para todos los roles privilegiados.
- **Pilar WA**: Security.

## ID-03 — JWT sin rotación

- **Descripción**: Auth service emite JWT firmado RS256 con key fija.
- **Impacto**: Compromiso de key = forgeo histórico.
- **Mitigación**: Rotación trimestral de JWKs + soporte 2 keys simultáneas (kid header).
- **Pilar WA**: Security.

## ID-04 — Access keys humanas

- **Descripción**: Algunos usuarios IAM con access keys (vs SSO).
- **Impacto**: Riesgo si keys leakeadas.
- **Mitigación**: Migrar 100% humanos a IAM Identity Center + SSO + STS short-lived. Detección con Access Analyzer.
- **Pilar WA**: Security.

## ID-05 — OIDC sin audience binding

- **Descripción**: Tokens OIDC servicio a servicio aceptan audience genérico.
- **Impacto**: Token de un servicio reusable en otro.
- **Mitigación**: `aud` específico por consumidor + validación estricta.
- **Pilar WA**: Security.
