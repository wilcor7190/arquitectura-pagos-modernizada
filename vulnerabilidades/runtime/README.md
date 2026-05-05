# Vulnerabilidades — Dominio: Runtime / Kubernetes

| ID | Hallazgo | Severidad | CVSS | Esfuerzo | Estado |
|---|---|---|---|---|---|
| RT-01 | Pods corriendo como root | Alta | 7.8 | S | Identificada |
| RT-02 | Sin NetworkPolicy default-deny | Alta | 7.1 | S | Identificada |
| RT-03 | Sin Pod Security Admission `restricted` | Media | 5.4 | S | Identificada |
| RT-04 | Sin Falco / runtime detection | Media | 5.0 | M | Identificada |
| RT-05 | Sin resource limits en pods | Media | 4.8 | S | Identificada |

## RT-01 — Pods root

- **Descripción**: Charts heredados ejecutan como UID 0.
- **Impacto**: Container escape más probable + acceso privilegiado al kernel.
- **Mitigación**: `runAsNonRoot: true`, `readOnlyRootFilesystem: true`, `allowPrivilegeEscalation: false`. Imágenes distroless con UID fijo.
- **Pilar WA**: Security.

## RT-02 — Sin NetworkPolicy

- **Descripción**: Pods se comunican sin restricciones por namespace.
- **Impacto**: Lateral movement post-compromiso.
- **Mitigación**: NetworkPolicy default-deny por namespace + permitir explícitamente flujos requeridos. Cilium/AWS VPC Network Policy.
- **Pilar WA**: Security.

## RT-03 — Sin PSA restricted

- **Descripción**: Namespace acepta pods con privilegios elevados.
- **Impacto**: Workload puede correr con `privileged: true`.
- **Mitigación**: Habilitar `pod-security.kubernetes.io/enforce: restricted` por namespace prod.
- **Pilar WA**: Security.

## RT-04 — Sin runtime detection

- **Descripción**: No hay Falco ni equivalente para detectar comportamientos sospechosos en runtime.
- **Impacto**: Compromiso pasa desapercibido.
- **Mitigación**: Falco con reglas custom + alertas a EventBridge.
- **Pilar WA**: Security, Operational Excellence.

## RT-05 — Sin resource limits

- **Descripción**: Algunos deployments sin `requests/limits`.
- **Impacto**: Noisy neighbor; OOMKill cluster wide.
- **Mitigación**: Admission policy (Kyverno) que requiere requests/limits. Default LimitRange por namespace.
- **Pilar WA**: Reliability, Performance, Cost.
