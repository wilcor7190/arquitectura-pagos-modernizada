package com.banca.payments.adapter.in.rest;

import com.banca.payments.adapter.in.rest.dto.*;
import com.banca.payments.adapter.in.rest.exception.GlobalExceptionHandler.TransactionNotFoundException;
import com.banca.payments.adapter.in.rest.mapper.TransactionRestMapper;
import com.banca.payments.application.command.CreateTransactionCommand;
import com.banca.payments.application.port.in.CreateTransactionUseCase;
import com.banca.payments.application.port.in.GetTransactionUseCase;
import com.banca.payments.application.port.in.ListTransactionsUseCase;
import com.banca.payments.domain.model.Transaction;
import com.banca.payments.domain.model.TransactionStatus;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * REST controller for transaction endpoints.
 * Adapter layer — translates HTTP to application use cases.
 */
@RestController
@RequestMapping("/v1/transactions")
@Tag(name = "Transactions", description = "Payment transaction management API")
public class TransactionController {

    private static final Logger log = LoggerFactory.getLogger(TransactionController.class);

    private final CreateTransactionUseCase createTransactionUseCase;
    private final GetTransactionUseCase getTransactionUseCase;
    private final ListTransactionsUseCase listTransactionsUseCase;
    private final TransactionRestMapper mapper;
    private final Counter createdCounter;
    private final Counter idempotencyHitCounter;
    private final Timer transactionTimer;

    public TransactionController(
            CreateTransactionUseCase createTransactionUseCase,
            GetTransactionUseCase getTransactionUseCase,
            ListTransactionsUseCase listTransactionsUseCase,
            TransactionRestMapper mapper,
            MeterRegistry meterRegistry) {
        this.createTransactionUseCase = createTransactionUseCase;
        this.getTransactionUseCase = getTransactionUseCase;
        this.listTransactionsUseCase = listTransactionsUseCase;
        this.mapper = mapper;
        this.createdCounter = Counter.builder("payments.transactions.created.total")
            .description("Total transactions created")
            .tag("status", "CREATED")
            .register(meterRegistry);
        this.idempotencyHitCounter = Counter.builder("payments.idempotency.hit.total")
            .description("Total idempotency cache hits")
            .register(meterRegistry);
        this.transactionTimer = Timer.builder("payments.transactions.duration.seconds")
            .description("Transaction creation duration")
            .register(meterRegistry);
    }

    @PostMapping(
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(
        summary = "Create a payment transaction",
        description = """
            Creates a new payment transaction. Requires an Idempotency-Key header to prevent duplicate submissions.

            **Idempotency behavior:**
            - Same key + same body → 200 OK (returns existing transaction)
            - Same key + different body → 409 Conflict
            - New key → 201 Created

            **Validations:**
            - sourceAccountId and destinationAccountId must be different
            - amount must be between 0.01 and 999,999,999.99
            - currency must be one of: USD, EUR, COP, MXN, ARS, PEN, BRL, CLP
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201", description = "Transaction created successfully",
            headers = {
                @Header(name = "Location", description = "URL of the created transaction"),
                @Header(name = "X-Transaction-Id", description = "Transaction UUID"),
                @Header(name = "X-Correlation-Id", description = "Correlation ID for tracing")
            },
            content = @Content(schema = @Schema(implementation = TransactionResponse.class),
                examples = @ExampleObject(value = """
                    {
                      "id": "550e8400-e29b-41d4-a716-446655440000",
                      "idempotencyKey": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
                      "sourceAccountId": "CO001122334455667788",
                      "destinationAccountId": "CO009988776655443322",
                      "amount": 1500.50,
                      "currency": "COP",
                      "status": "CREATED",
                      "createdAt": "2026-05-04T10:30:00Z",
                      "updatedAt": "2026-05-04T10:30:00Z"
                    }
                    """))
        ),
        @ApiResponse(
            responseCode = "200", description = "Idempotent response — transaction already exists with same body",
            content = @Content(schema = @Schema(implementation = TransactionResponse.class))
        ),
        @ApiResponse(
            responseCode = "400", description = "Validation error",
            content = @Content(mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetailsResponse.class))
        ),
        @ApiResponse(
            responseCode = "409", description = "Idempotency-Key reused with different body",
            content = @Content(mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetailsResponse.class))
        ),
        @ApiResponse(
            responseCode = "422", description = "Domain rule violation (e.g., same source/destination account)",
            content = @Content(mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetailsResponse.class))
        ),
        @ApiResponse(
            responseCode = "500", description = "Internal server error",
            content = @Content(mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetailsResponse.class))
        )
    })
    public ResponseEntity<TransactionResponse> createTransaction(
            @Parameter(description = "Unique key to prevent duplicate requests. Use a UUID v4.", required = true,
                example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
            @RequestHeader("Idempotency-Key") String idempotencyKey,

            @Parameter(description = "Optional correlation ID for distributed tracing. Generated if not provided.",
                example = "trace-abc-123")
            @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId,

            @Valid @RequestBody(required = true)
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Transaction creation payload",
                content = @Content(
                    schema = @Schema(implementation = CreateTransactionRequest.class),
                    examples = @ExampleObject(name = "COP Transfer", value = """
                        {
                          "sourceAccountId": "CO001122334455667788",
                          "destinationAccountId": "CO009988776655443322",
                          "amount": 1500.50,
                          "currency": "COP"
                        }
                        """)
                )
            )
            CreateTransactionRequest request) {

        String correlId = resolveCorrelationId(correlationId);
        MDC.put("correlationId", correlId);

        return transactionTimer.record(() -> {
            try {
                CreateTransactionCommand command = new CreateTransactionCommand(
                    idempotencyKey,
                    request.getSourceAccountId(),
                    request.getDestinationAccountId(),
                    request.getAmount(),
                    request.getCurrency(),
                    correlId
                );

                CreateTransactionUseCase.CreateResult result = createTransactionUseCase.execute(command);
                TransactionResponse response = mapper.toResponse(result.transaction());

                if (result.isNew()) {
                    createdCounter.increment();
                    URI location = ServletUriComponentsBuilder
                        .fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(result.transaction().getId())
                        .toUri();
                    return ResponseEntity.created(location)
                        .header("X-Transaction-Id", result.transaction().getId().toString())
                        .header("X-Correlation-Id", correlId)
                        .body(response);
                } else {
                    idempotencyHitCounter.increment();
                    return ResponseEntity.ok()
                        .header("X-Transaction-Id", result.transaction().getId().toString())
                        .header("X-Correlation-Id", correlId)
                        .body(response);
                }
            } finally {
                MDC.remove("correlationId");
            }
        });
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
        summary = "Get transaction by ID",
        description = "Retrieves a single payment transaction by its UUID."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Transaction found",
            content = @Content(schema = @Schema(implementation = TransactionResponse.class))),
        @ApiResponse(responseCode = "404", description = "Transaction not found",
            content = @Content(mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetailsResponse.class)))
    })
    public ResponseEntity<TransactionResponse> getTransaction(
            @Parameter(description = "Transaction UUID", required = true,
                example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID id,

            @Parameter(description = "Correlation ID for tracing")
            @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId) {

        MDC.put("correlationId", resolveCorrelationId(correlationId));
        MDC.put("transactionId", id.toString());

        try {
            return getTransactionUseCase.execute(id)
                .map(tx -> ResponseEntity.ok(mapper.toResponse(tx)))
                .orElseThrow(() -> new TransactionNotFoundException(id.toString()));
        } finally {
            MDC.remove("correlationId");
            MDC.remove("transactionId");
        }
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
        summary = "List transactions",
        description = "Returns a paginated list of transactions with optional filters by status and date range."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Paginated list of transactions",
            content = @Content(schema = @Schema(implementation = PagedResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid query parameters",
            content = @Content(mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetailsResponse.class)))
    })
    public ResponseEntity<PagedResponse<TransactionResponse>> listTransactions(
            @Parameter(description = "Filter by status", schema = @Schema(allowableValues = {"CREATED", "VALIDATED", "AUTHORIZED", "SETTLED", "REJECTED", "REVERSED"}))
            @RequestParam(required = false) TransactionStatus status,

            @Parameter(description = "Filter from date (inclusive, UTC)", example = "2026-05-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,

            @Parameter(description = "Filter to date (inclusive, UTC)", example = "2026-05-31")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,

            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Page size (1-100)", example = "20")
            @RequestParam(defaultValue = "20") int size) {

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("size must be between 1 and 100");
        }

        ListTransactionsUseCase.ListQuery query = new ListTransactionsUseCase.ListQuery(
            status, from, to, page, size
        );

        ListTransactionsUseCase.PagedResult result = listTransactionsUseCase.execute(query);

        List<TransactionResponse> content = result.transactions().stream()
            .map(mapper::toResponse)
            .collect(Collectors.toList());

        PagedResponse<TransactionResponse> response = new PagedResponse<>(
            content, result.page(), result.size(), result.totalElements(), result.totalPages()
        );

        return ResponseEntity.ok(response);
    }

    private String resolveCorrelationId(String correlationId) {
        return (correlationId != null && !correlationId.isBlank())
            ? correlationId
            : UUID.randomUUID().toString();
    }
}
