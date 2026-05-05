# 03 — RAG y Vector Search

## Pipeline RAG

```
[Documentos: runbooks, ADRs, post-mortems, docs]
        │ ingesta
        ▼
[Cleaning + Chunking (500-1000 tokens)]
        │
        ▼
[Embeddings: Bedrock Titan / Cohere]
        │
        ▼
[OpenSearch Vector Store (k-NN, HNSW)]
        ▲
        │ retrieve top-k
[Pregunta usuario] ──► [Asistente IA] ──► [LLM Claude + contexto]
```

## OpenSearch como vector store

- Plugin k-NN con HNSW (ef_construction=512, m=16).
- Dimensionalidad: 1024 (Titan) o 1536 (Cohere v3).
- Reindex periódico (semanal) con embeddings actualizados.
- Filtros por dominio (`team`, `severity`, `date`).

## Chunking strategy

| Tipo doc | Chunk size | Overlap |
|---|---|---|
| Runbook | 800 tokens | 100 |
| ADR | 600 tokens | 80 |
| Post-mortem | 1000 tokens | 120 |
| Código | función completa | n/a |

## Calidad y métricas

- **Recall@5**: > 85% (validado contra golden set).
- **Hallucination rate**: < 3% (manual review trimestral).
- **Latencia retrieval**: < 200 ms p99.
- **Latencia E2E (RAG + LLM)**: < 3s p95.

## Guardrails

- Bedrock Guardrails para prompt injection y temas prohibidos.
- Filtros previos: PII detection (Macie patterns).
- Filtros posteriores: detección de PAN/CVV en respuestas.
- Logs: prompt + respuesta (con redacción) en S3 con Object Lock.

## Refresco de conocimiento

- Webhook desde GitLab/Confluence → Lambda → embedding → OpenSearch.
- TTL de embeddings: ninguno (immutable hasta nueva versión doc).
- Versioning de embeddings model (rollback posible).
