package com.banca.payments.adapter.in.rest;

import com.banca.payments.adapter.in.rest.dto.CreateTransactionRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for TransactionController.
 * Uses Testcontainers (PostgreSQL 16 + Kafka KRaft + Redis 7) — requires Docker.
 * Run with: mvn -B verify
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers
class TransactionControllerIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
            DockerImageName.parse("postgres:16-alpine"))
        .withDatabaseName("paymentsdb")
        .withUsername("payments")
        .withPassword("payments123");

    @Container
    static KafkaContainer kafka = new KafkaContainer(
            DockerImageName.parse("confluentinc/cp-kafka:7.5.0"));

    @Container
    static GenericContainer<?> redis = new GenericContainer<>(
            DockerImageName.parse("redis:7-alpine"))
        .withExposedPorts(6379);

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        // PostgreSQL — override datasource and re-enable Flyway (test profile disables it).
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.flyway.enabled", () -> "true");
        registry.add("spring.flyway.url", postgres::getJdbcUrl);
        registry.add("spring.flyway.user", postgres::getUsername);
        registry.add("spring.flyway.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");

        // Kafka
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);

        // Redis
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void happyPath_postTransaction_returns201() throws Exception {
        CreateTransactionRequest request = new CreateTransactionRequest();
        request.setSourceAccountId("CO001122334455667788");
        request.setDestinationAccountId("CO009988776655443322");
        request.setAmount(new BigDecimal("1500.50"));
        request.setCurrency("COP");

        mockMvc.perform(post("/v1/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Idempotency-Key", UUID.randomUUID().toString())
                .header("X-Correlation-Id", UUID.randomUUID().toString())
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNotEmpty())
            .andExpect(jsonPath("$.status").value("CREATED"))
            .andExpect(jsonPath("$.amount").value(1500.50))
            .andExpect(jsonPath("$.currency").value("COP"))
            .andExpect(header().exists("Location"))
            .andExpect(header().exists("X-Transaction-Id"))
            .andExpect(header().exists("X-Correlation-Id"));
    }

    @Test
    void idempotencyRepeat_sameKeyAndBody_returns200() throws Exception {
        String idempotencyKey = UUID.randomUUID().toString();
        CreateTransactionRequest request = new CreateTransactionRequest();
        request.setSourceAccountId("CO001122334455667788");
        request.setDestinationAccountId("CO009988776655443322");
        request.setAmount(new BigDecimal("500.00"));
        request.setCurrency("USD");

        String body = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/v1/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Idempotency-Key", idempotencyKey)
                .content(body))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/v1/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Idempotency-Key", idempotencyKey)
                .content(body))
            .andExpect(status().isOk());
    }

    @Test
    void idempotencyConflict_sameKeyDifferentBody_returns409() throws Exception {
        String idempotencyKey = UUID.randomUUID().toString();

        CreateTransactionRequest request1 = new CreateTransactionRequest();
        request1.setSourceAccountId("CO001122334455667788");
        request1.setDestinationAccountId("CO009988776655443322");
        request1.setAmount(new BigDecimal("100.00"));
        request1.setCurrency("USD");

        CreateTransactionRequest request2 = new CreateTransactionRequest();
        request2.setSourceAccountId("CO001122334455667788");
        request2.setDestinationAccountId("CO009988776655443322");
        request2.setAmount(new BigDecimal("999.00"));
        request2.setCurrency("USD");

        mockMvc.perform(post("/v1/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Idempotency-Key", idempotencyKey)
                .content(objectMapper.writeValueAsString(request1)))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/v1/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Idempotency-Key", idempotencyKey)
                .content(objectMapper.writeValueAsString(request2)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.type").value("https://api.banca.com/problems/idempotency-conflict"));
    }

    @Test
    void validationFailed_negativeAmount_returns400() throws Exception {
        CreateTransactionRequest request = new CreateTransactionRequest();
        request.setSourceAccountId("CO001122334455667788");
        request.setDestinationAccountId("CO009988776655443322");
        request.setAmount(new BigDecimal("-100.00"));
        request.setCurrency("COP");

        mockMvc.perform(post("/v1/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Idempotency-Key", UUID.randomUUID().toString())
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentType("application/problem+json"))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void validationFailed_invalidCurrency_returns400() throws Exception {
        CreateTransactionRequest request = new CreateTransactionRequest();
        request.setSourceAccountId("CO001122334455667788");
        request.setDestinationAccountId("CO009988776655443322");
        request.setAmount(new BigDecimal("100.00"));
        request.setCurrency("GBP");

        mockMvc.perform(post("/v1/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Idempotency-Key", UUID.randomUUID().toString())
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void domainRuleViolation_sameAccounts_returns422() throws Exception {
        CreateTransactionRequest request = new CreateTransactionRequest();
        request.setSourceAccountId("CO001122334455667788");
        request.setDestinationAccountId("CO001122334455667788");
        request.setAmount(new BigDecimal("100.00"));
        request.setCurrency("COP");

        mockMvc.perform(post("/v1/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Idempotency-Key", UUID.randomUUID().toString())
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.status").value(422));
    }

    @Test
    void getByIdNonExistent_returns404() throws Exception {
        mockMvc.perform(get("/v1/transactions/{id}", UUID.randomUUID())
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void listTransactions_returns200WithPaginationMetadata() throws Exception {
        mockMvc.perform(get("/v1/transactions")
                .param("page", "0")
                .param("size", "10")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.page").value(0))
            .andExpect(jsonPath("$.size").value(10))
            .andExpect(jsonPath("$.totalElements").isNumber())
            .andExpect(jsonPath("$.totalPages").isNumber());
    }

    @Test
    void missingIdempotencyKey_returns400() throws Exception {
        CreateTransactionRequest request = new CreateTransactionRequest();
        request.setSourceAccountId("CO001122334455667788");
        request.setDestinationAccountId("CO009988776655443322");
        request.setAmount(new BigDecimal("100.00"));
        request.setCurrency("COP");

        mockMvc.perform(post("/v1/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());
    }
}
