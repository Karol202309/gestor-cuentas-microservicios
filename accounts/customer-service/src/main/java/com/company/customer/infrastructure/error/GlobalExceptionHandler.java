package com.company.customer.infrastructure.error;

import com.company.customer.domain.exception.BusinessException;
import com.company.customer.domain.exception.DuplicateIdentificationException;
import com.company.customer.domain.exception.NotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> handleNotFoundException(NotFoundException ex, ServerWebExchange exchange) {
        log.error("Not found exception: {}", ex.getMessage());
        ApiError apiError = new ApiError(
                LocalDateTime.now(),
                ex.getMessage(),
                exchange.getRequest().getPath().value()
        );
        return new ResponseEntity<>(apiError, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> handleBusinessException(BusinessException ex, ServerWebExchange exchange) {
        log.error("Business exception: {}", ex.getMessage());
        ApiError apiError = new ApiError(
                LocalDateTime.now(),
                ex.getMessage(),
                exchange.getRequest().getPath().value()
        );
        return new ResponseEntity<>(apiError, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DuplicateIdentificationException.class)
    public ResponseEntity<ApiError> handleDuplicateIdentificationException(DuplicateIdentificationException ex, ServerWebExchange exchange) {
        log.error("Duplicate identification exception: {}", ex.getMessage());
        ApiError apiError = new ApiError(
                LocalDateTime.now(),
                ex.getMessage(),
                exchange.getRequest().getPath().value()
        );
        return new ResponseEntity<>(apiError, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrityViolationException(DataIntegrityViolationException ex, ServerWebExchange exchange) {
        log.error("Data integrity violation exception: {}", ex.getMessage());

        String message = "Data integrity constraint violation";
        if (ex.getMessage() != null && ex.getMessage().toUpperCase().contains("IDENTIFICATION")) {
            message = "The identification already exists. Please use a unique identification.";
        }

        ApiError apiError = new ApiError(
                LocalDateTime.now(),
                message,
                exchange.getRequest().getPath().value()
        );
        return new ResponseEntity<>(apiError, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<ApiError> handleDuplicateKeyException(DuplicateKeyException ex, ServerWebExchange exchange) {
        log.error("Duplicate key exception: {}", ex.getMessage());

        String message = "The identification is already registered in the system";
        if (ex.getMessage() != null && ex.getMessage().toUpperCase().contains("IDENTIFICATION")) {
            message = "The identification already exists. Please use a unique identification.";
        }

        ApiError apiError = new ApiError(
                LocalDateTime.now(),
                message,
                exchange.getRequest().getPath().value()
        );
        return new ResponseEntity<>(apiError, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<ApiError> handleValidationException(WebExchangeBindException ex, ServerWebExchange exchange) {
        log.error("Validation exception: {}", ex.getMessage());
        String errorMessage = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        ApiError apiError = new ApiError(
                LocalDateTime.now(),
                "Validation failed: " + errorMessage,
                exchange.getRequest().getPath().value()
        );
        return new ResponseEntity<>(apiError, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGenericException(Exception ex, ServerWebExchange exchange) {
        log.error("Unexpected exception: ", ex);
        ApiError apiError = new ApiError(
                LocalDateTime.now(),
                "An unexpected error occurred",
                exchange.getRequest().getPath().value()
        );
        return new ResponseEntity<>(apiError, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

