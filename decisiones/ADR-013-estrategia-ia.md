# ADR-013: Estrategia IA — Bedrock (Claude) + SageMaker + RAG con OpenSearch

- **Estado:** Aceptado
- **Fecha:** 2026-05-04
- **Decisores:** CTO, Líder Datos, Líder Arquitectura, Compliance
- **Pilares Well-Architected impactados:** Operational Excellence, Security, Cost Optimization

## Contexto

Necesitamos IA generativa (asistente operativo, summarization) y predictiva (anti-fraude, anomalías) sin construir desde cero, con controles bancarios.

## Drivers

- Time-to-value rápido en IA generativa.
- Privacy: datos sensibles no salen de la cuenta AWS.
- Costo controlado.
- Compliance regulatoria (auditoría, explicabilidad).

## Opciones consideradas

1. **Bedrock + SageMaker (managed AWS)** — datos en cuenta, modelos top-tier (Claude).
2. **OpenAI / Azure OpenAI directo** — buen modelo, pero exfiltra datos fuera.
3. **Self-hosted (GPU EKS) Llama 3** — control total, costo y operación altos.

## Decisión

- **Bedrock + Claude Sonnet/Haiku** para LLM generativo (asistentes, RAG, resúmenes).
- **SageMaker** para predictivos (XGBoost fraude, Isolation Forest, Prophet).
- **OpenSearch** como vector store (RAG).
- **MCP server** custom para herramientas seguras.

## Consecuencias

### Positivas
- Sin egress de datos a terceros.
- Modelos top-tier con SLA AWS.
- Integración nativa IRSA, KMS, CloudTrail.

### Negativas / Trade-offs
- Lock-in a Bedrock para LLM (mitigado: prompt+RAG portables).
- Modelos LLM evolucionan rápido — disciplina de evaluación trimestral.

## Comparación

| Criterio | Bedrock | OpenAI directo | Self-hosted |
|---|---|---|---|
| Datos en cuenta | Sí | No | Sí |
| Costo inicial | Bajo (token-based) | Bajo | Alto (GPU) |
| Compliance | AWS posture | Negociar | Total |
| Modelos top | Claude, otros | GPT-4 | Llama 3 |

## Validación

- Asistente operativo: > 80% de respuestas útiles según feedback.
- Fraude: precision > 95%, recall > 90%.
- Costo IA total < $3k/mes.

## Referencias
- AWS Bedrock + Claude docs.
