package com.banca.payments.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 3.0 configuration for Swagger UI.
 * Annotations drive documentation generation — no manual YAML/JSON writing.
 */
@OpenAPIDefinition(
    info = @Info(
        title = "Payments Service API",
        version = "1.0.0",
        description = """
            Microservicio de procesamiento de transacciones de pago. Parte del POC de Modernización de la Plataforma de Pagos.

            ## Funcionalidades
            - Crear transacciones de pago con idempotencia garantizada
            - Consultar estado de transacciones
            - Listar transacciones con filtros y paginación

            ## Patrones implementados
            - **Hexagonal Architecture**: dominio puro sin dependencias externas
            - **Outbox Pattern**: publicación garantizada a Kafka via tabla outbox
            - **Idempotency**: Redis cache con SHA-256 del body para detectar duplicados

            ## Seguridad
            La autenticación es manejada por el API Gateway (ADR-010). Este servicio no requiere tokens.
            """,
        contact = @Contact(
            name = "William Corredor",
            email = "wilcor7190@gmail.com"
        ),
        license = @License(name = "MIT", url = "https://opensource.org/licenses/MIT")
    ),
    servers = {
        @Server(url = "http://localhost:8080", description = "Local Development"),
        @Server(url = "https://api-dev.banca.com", description = "Development Environment")
    }
)
@Configuration
public class OpenApiConfig {
}
