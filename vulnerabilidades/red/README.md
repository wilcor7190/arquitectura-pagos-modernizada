# Vulnerabilidades — Dominio: Red

| ID | Hallazgo | Severidad | CVSS | Esfuerzo | Estado |
|---|---|---|---|---|---|
| RED-01 | NACLs por defecto demasiado permisivas en subnets DB | Alta | 7.4 | S | Identificada |
| RED-02 | Falta WAF rate-limit por IP en API pública | Alta | 7.1 | S | Identificada |
| RED-03 | DNS resolver sin DoT/DoH (escucha cleartext intra-VPC) | Media | 5.3 | M | Identificada |
| RED-04 | Endpoint público de bastion sin Session Manager | Alta | 7.5 | S | Identificada |
| RED-05 | VPC Flow Logs no cubren todas las ENIs | Media | 4.8 | S | Identificada |

## RED-01 — NACLs por defecto permisivas

- **Descripción**: La subnet DB acepta tráfico desde cualquier subnet privada por NACL default. Reduce la defensa-en-profundidad si un pod es comprometido.
- **Impacto**: Movimiento lateral hacia Aurora desde pods no autorizados.
- **Mitigación**: NACLs explícitas: solo tráfico desde subnets EKS específicas en puertos 5432 y 6379. Esfuerzo S.
- **Pilar WA**: Security.

## RED-02 — Sin rate-limit por IP en WAF

- **Descripción**: WAF no tiene regla `RateBasedRule` por IP. Atacante puede generar tráfico legítimo en patrón.
- **Impacto**: Posibilidad de DoS de bajo volumen y enumeración.
- **Mitigación**: Regla rate-based 2000 req/5min por IP + bloqueo automático 1h.
- **Pilar WA**: Security, Reliability.

## RED-03 — DNS sin cifrado

- **Descripción**: Resolución DNS interna (Route53 Resolver) en cleartext.
- **Impacto**: Snooping de patrones de consulta intra-VPC.
- **Mitigación**: Habilitar DoH endpoints; usar private hosted zones; revisar políticas.
- **Pilar WA**: Security.

## RED-04 — Bastion público sin SSM

- **Descripción**: Acceso operativo expone bastion EC2.
- **Impacto**: Superficie expuesta + secret rotation issues.
- **Mitigación**: SSM Session Manager con IAM + MFA, sin SSH abierto. Eliminar bastion público.
- **Pilar WA**: Security, Operational Excellence.

## RED-05 — Flow Logs incompletos

- **Descripción**: Algunas ENIs (ALB, NAT) no tienen Flow Logs detallados.
- **Impacto**: Investigación forense limitada.
- **Mitigación**: Habilitar VPC Flow Logs nivel ENI con destino S3 + GuardDuty.
- **Pilar WA**: Security, Operational Excellence.
