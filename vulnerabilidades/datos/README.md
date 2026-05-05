# Vulnerabilidades — Dominio: Datos

| ID | Hallazgo | Severidad | CVSS | Esfuerzo | Estado |
|---|---|---|---|---|---|
| DAT-01 | PAN almacenado sin tokenización | Crítica | 9.4 | M | Identificada |
| DAT-02 | KMS keys sin rotación automática | Alta | 6.8 | S | Identificada |
| DAT-03 | Logs aplicación contienen datos sensibles (sin redacción) | Alta | 7.5 | S | Identificada |
| DAT-04 | Backups Aurora sin verificación periódica de restore | Media | 5.1 | S | Identificada |
| DAT-05 | S3 audit sin Object Lock (mutable) | Alta | 7.2 | S | Identificada |

## DAT-01 — PAN sin tokenización

- **Descripción**: Algunos servicios almacenan PAN cifrado pero accesible. Aumenta scope PCI-DSS.
- **Impacto**: Exfiltración masiva en breach + multas regulatorias.
- **Mitigación**: Tokenizar PAN al ingresar; almacenar token + last4 + bin solo. Vault dedicado o servicio tokenization.
- **Pilar WA**: Security.

## DAT-02 — KMS sin rotación

- **Descripción**: CMKs creadas sin `EnableKeyRotation`.
- **Impacto**: Key reuse prolongado eleva riesgo cripto.
- **Mitigación**: Habilitar rotación automática 90 días + auditoría.
- **Pilar WA**: Security.

## DAT-03 — Logs con sensibles

- **Descripción**: Logs ERROR a veces incluyen request body con PII.
- **Impacto**: Logs persisten 7 años → riesgo prolongado.
- **Mitigación**: Filtros de redacción en OTel Collector + Fluent Bit (regex PAN, CVV, JWT, password). Tests automáticos en CI.
- **Pilar WA**: Security.

## DAT-04 — Backups sin verificación

- **Descripción**: PITR Aurora habilitado pero sin restore periódico de validación.
- **Impacto**: Incidente DR podría descubrir backup corrupto.
- **Mitigación**: Job mensual: restore a entorno aislado + validación checksums.
- **Pilar WA**: Reliability.

## DAT-05 — S3 audit mutable

- **Descripción**: Bucket de audit logs no tiene Object Lock.
- **Impacto**: Atacante con write puede borrar evidencia.
- **Mitigación**: S3 Object Lock modo Compliance 7 años + KMS + bucket policy deny delete.
- **Pilar WA**: Security, Operational Excellence.
