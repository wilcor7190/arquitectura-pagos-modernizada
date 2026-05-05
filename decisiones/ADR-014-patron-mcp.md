# ADR-014: Patrón MCP — Servidor MCP custom con tools acotadas

- **Estado:** Aceptado
- **Fecha:** 2026-05-04
- **Decisores:** Líder Arquitectura, Líder Seguridad
- **Pilares Well-Architected impactados:** Security, Operational Excellence

## Contexto

Para que asistentes IA accedan datos y operaciones de la plataforma de manera segura y auditable, necesitamos protocolo estandarizado.

## Drivers

- Reusabilidad entre asistentes (operativo, dev, soporte).
- Auditoría total de toolcalls.
- Allowlist explícita por rol.
- Estándar abierto (no propietario).

## Opciones consideradas

1. **MCP (Model Context Protocol)** — abierto, naciente pero adoptado por Anthropic/etc.
2. **Function calling propietario por LLM** — atado al proveedor.
3. **REST API tradicional + agente custom** — reinventar la rueda.

## Decisión

**Implementamos un servidor MCP** (`pagos-mcp`) en EKS exponiendo tools read-only por defecto, con human-in-the-loop para escrituras.

## Consecuencias

### Positivas
- Cliente-agnóstico (Claude, otros LLM, herramientas dev).
- Auditoría centralizada.
- Permisos finos por tool.

### Negativas / Trade-offs
- Tecnología joven; velocidad de evolución.
- Equipo debe especializarse.

## Validación
- 100% toolcalls auditadas.
- 0 incidentes de prompt-injection con éxito en prod.

## Referencias
- modelcontextprotocol.io
