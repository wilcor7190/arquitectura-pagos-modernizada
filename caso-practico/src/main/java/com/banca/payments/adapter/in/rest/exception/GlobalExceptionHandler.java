package com.banca.payments.adapter.in.rest.exception;

import com.banca.payments.adapter.in.rest.dto.ProblemDetailsResponse;
import com.banca.payments.application.service.CreateTransactionService.IdempotencyConflictException;
import com.banca.payments.domain.exception.DomainException;
import com.banca.payments.domain.exception.InvalidAmountException;
import com.banca.payments.domain.exception.InvalidCurrencyException;
import com.banca.payments.domain.exception.SameAccountException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Global exception handler implementing RFC 7807 Problem Details for all error responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String PROBLEM_BASE = "https://api.banca.com/problems/";

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetailsResponse> handleValidationException(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        List<ProblemDetailsResponse.FieldError> fieldErrors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(fe -> new ProblemDetailsResponse.FieldError(
                fe.getField(), fe.getDefaultMessage(), fe.getRejectedValue()
            ))
            .collect(Collectors.toList());

        ProblemDetailsResponse problem = buildProblem(
            PROBLEM_BASE + "validation-error",
            "Validation Error",
            400,
            "One or more fields failed validation",
            request.getRequestURI()
        );
        problem.setErrors(fieldErrors);

        log.warn("Validation error: {} fields failed", fieldErrors.size());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .body(problem);
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ProblemDetailsResponse> handleMissingHeader(
            MissingRequestHeaderException ex, HttpServletRequest request) {

        ProblemDetailsResponse problem = buildProblem(
            PROBLEM_BASE + "missing-header",
            "Missing Required Header",
            400,
            "Required header '" + ex.getHeaderName() + "' is missing",
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .body(problem);
    }

    @ExceptionHandler(IdempotencyConflictException.class)
    public ResponseEntity<ProblemDetailsResponse> handleIdempotencyConflict(
            IdempotencyConflictException ex, HttpServletRequest request) {

        ProblemDetailsResponse problem = buildProblem(
            PROBLEM_BASE + "idempotency-conflict",
            "Idempotency Conflict",
            409,
            ex.getMessage(),
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .body(problem);
    }

    @ExceptionHandler({InvalidAmountException.class, InvalidCurrencyException.class, SameAccountException.class})
    public ResponseEntity<ProblemDetailsResponse> handleDomainRuleViolation(
            DomainException ex, HttpServletRequest request) {

        ProblemDetailsResponse problem = buildProblem(
            PROBLEM_BASE + "domain-rule-violation",
            "Domain Rule Violation",
            422,
            ex.getMessage(),
            request.getRequestURI()
        );
        log.warn("Domain rule violation: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .body(problem);
    }

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ProblemDetailsResponse> handleDomainException(
            DomainException ex, HttpServletRequest request) {

        ProblemDetailsResponse problem = buildProblem(
            PROBLEM_BASE + "domain-error",
            "Domain Error",
            422,
            ex.getMessage(),
            request.getRequestURI()
        );
        log.warn("Domain exception: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .body(problem);
    }

    @ExceptionHandler(TransactionNotFoundException.class)
    public ResponseEntity<ProblemDetailsResponse> handleNotFound(
            TransactionNotFoundException ex, HttpServletRequest request) {

        ProblemDetailsResponse problem = buildProblem(
            PROBLEM_BASE + "not-found",
            "Transaction Not Found",
            404,
            ex.getMessage(),
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .body(problem);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetailsResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {

        ProblemDetailsResponse problem = buildProblem(
            PROBLEM_BASE + "invalid-parameter",
            "Invalid Parameter",
            400,
            "Parameter '" + ex.getName() + "' has invalid value: " + ex.getValue(),
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .body(problem);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ProblemDetailsResponse> handleNoResourceFound(
            NoResourceFoundException ex, HttpServletRequest request) {

        ProblemDetailsResponse problem = buildProblem(
            PROBLEM_BASE + "endpoint-not-found",
            "Endpoint Not Found",
            404,
            "No endpoint found for " + request.getMethod() + " " + request.getRequestURI(),
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .body(problem);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemDetailsResponse> handleIllegalArgument(
            IllegalArgumentException ex, HttpServletRequest request) {

        ProblemDetailsResponse problem = buildProblem(
            PROBLEM_BASE + "invalid-argument",
            "Invalid Argument",
            400,
            ex.getMessage(),
            request.getRequestURI()
        );
        log.warn("Invalid argument: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .body(problem);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetailsResponse> handleGenericException(
            Exception ex, HttpServletRequest request) {

        log.error("Unexpected error processing request to {}", request.getRequestURI(), ex);
        ProblemDetailsResponse problem = buildProblem(
            PROBLEM_BASE + "internal-error",
            "Internal Server Error",
            500,
            "An unexpected error occurred. Please try again later.",
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .body(problem);
    }

    private ProblemDetailsResponse buildProblem(String type, String title, int status, String detail, String instance) {
        ProblemDetailsResponse problem = new ProblemDetailsResponse(type, title, status, detail, instance);
        problem.setCorrelationId(MDC.get("correlationId"));
        return problem;
    }

    /**
     * Exception thrown when a transaction is not found.
     */
    public static class TransactionNotFoundException extends RuntimeException {
        public TransactionNotFoundException(String id) {
            super("Transaction not found with id: " + id);
        }
    }
}
