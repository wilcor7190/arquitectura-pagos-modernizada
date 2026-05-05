package com.banca.payments.adapter.in.rest.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

/**
 * RFC 7807 Problem Details response.
 */
@Schema(description = "RFC 7807 Problem Details response for error cases")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProblemDetailsResponse {

    @Schema(description = "URI identifying the problem type", example = "https://api.banca.com/problems/validation-error")
    private String type;

    @Schema(description = "Short human-readable summary", example = "Validation Error")
    private String title;

    @Schema(description = "HTTP status code", example = "400")
    private int status;

    @Schema(description = "Human-readable explanation specific to this occurrence", example = "Field 'amount' must be greater than 0")
    private String detail;

    @Schema(description = "URI identifying this specific problem occurrence", example = "/v1/transactions")
    private String instance;

    @Schema(description = "Correlation ID for tracing", example = "550e8400-e29b-41d4-a716-446655440000")
    private String correlationId;

    @Schema(description = "Timestamp of the error")
    private Instant timestamp;

    @Schema(description = "List of field validation errors (only for 400 responses)")
    private List<FieldError> errors;

    public ProblemDetailsResponse() {
        this.timestamp = Instant.now();
    }

    public ProblemDetailsResponse(String type, String title, int status, String detail, String instance) {
        this();
        this.type = type;
        this.title = title;
        this.status = status;
        this.detail = detail;
        this.instance = instance;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
    public String getInstance() { return instance; }
    public void setInstance(String instance) { this.instance = instance; }
    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
    public List<FieldError> getErrors() { return errors; }
    public void setErrors(List<FieldError> errors) { this.errors = errors; }

    @Schema(description = "Individual field validation error")
    public static class FieldError {
        private String field;
        private String message;
        private Object rejectedValue;

        public FieldError(String field, String message, Object rejectedValue) {
            this.field = field;
            this.message = message;
            this.rejectedValue = rejectedValue;
        }

        public String getField() { return field; }
        public String getMessage() { return message; }
        public Object getRejectedValue() { return rejectedValue; }
    }
}
