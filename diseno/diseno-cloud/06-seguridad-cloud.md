# 06 — Seguridad Cloud (resumen)

## Capas de defensa (defense in depth)

| Capa | Servicios |
|---|---|
| Edge | CloudFront + WAF + Shield Advanced |
| Red | Security Groups + NACLs + VPC Flow Logs + GuardDuty |
| Identidad | IAM + IRSA + Cognito (clientes) + IAM Identity Center (humanos) |
| Aplicación | OAuth 2.0/OIDC + mTLS mesh + RFC 7807 errors |
| Datos | KMS (CMK rotación 90d) + TLS 1.3 + tokenización PAN |
| Operación | CloudTrail + Config + Security Hub + Inspector |
| Detección | GuardDuty + Macie + Detective + Falco |
| Respuesta | EventBridge → Lambda → Slack/PagerDuty + IR runbooks |

## Identidad y acceso

| Tipo | Mecanismo |
|---|---|
| Humanos | AWS IAM Identity Center + MFA obligatorio + SCPs |
| Workloads en EKS | IRSA (no static keys) |
| Servicios cross-account | IAM roles + ExternalID |
| Clientes finales | OAuth 2.0 + OIDC vía Cognito o Auth0 |
| Partners | mTLS + API Keys con rotación 90d |

## Cifrado

- **Reposo**: KMS CMK por servicio crítico (Aurora, DDB, S3, MSK, EBS, Redis).
- **Tránsito**: TLS 1.3 mínimo en cualquier link; mTLS interno (mesh).
- **Aplicación**: tokenización del PAN, hash de datos sensibles donde aplique.
- **Rotación KMS**: automática 90 días en CMK, rotación inmediata por incidente.

## Secrets

- AWS Secrets Manager (rotación automática Aurora, RDS).
- External Secrets Operator sincroniza a EKS.
- Prohibido: secretos en código, en variables de entorno fijas, en imágenes.

## Cumplimiento

- **PCI-DSS v4.0**: scope reducido por tokenización + segmentación.
- **SOX**: pipelines con segregación de funciones (deploy ≠ revisor).
- **Residencia**: datos en región local; replica DR dentro del mismo país.
- **Auditoría**: CloudTrail Lake con consultas SQL, retención 7 años S3 Object Lock.

## Detección y respuesta

- **GuardDuty**: 24/7, hallazgos a Security Hub.
- **Macie**: descubre PII en S3.
- **Inspector**: vulnerabilidades CVE en EC2/EKS/ECR continuous.
- **Config Rules**: 80+ reglas (CIS AWS Foundations + propias).
- **Security Hub**: estándar AFSBP + PCI-DSS + CIS.
- **Runbooks IR**: contención, erradicación, recuperación, lecciones.
