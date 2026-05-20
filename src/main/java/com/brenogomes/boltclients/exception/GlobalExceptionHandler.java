package com.brenogomes.boltclients.exception;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEntityNotFoundException(EntityNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of(HttpStatus.NOT_FOUND, ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of(HttpStatus.BAD_REQUEST, ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalStateException(IllegalStateException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ErrorResponse.of(HttpStatus.CONFLICT, ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException ex) {

        List<ErrorResponse.FieldViolation> violations = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> ErrorResponse.FieldViolation.of(
                        error.getField(),
                        error.getDefaultMessage()))
                .toList();

        ErrorResponse response = ErrorResponse.ofValidation(violations);
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of(HttpStatus.INTERNAL_SERVER_ERROR,
                        "Erro interno do servidor. Tente novamente mais tarde."));
    }

    // ─────────────────────────────────────────────
    // Response body
    // ─────────────────────────────────────────────

    public record ErrorResponse(
            int status,
            String error,
            String message,
            OffsetDateTime timestamp,
            List<FieldViolation> violations
    ) {

        public static ErrorResponse of(HttpStatus httpStatus, String message) {
            return new ErrorResponse(
                    httpStatus.value(),
                    httpStatus.getReasonPhrase(),
                    message,
                    OffsetDateTime.now(ZoneOffset.UTC),
                    null
            );
        }

        public static ErrorResponse ofValidation(List<FieldViolation> violations) {
            return new ErrorResponse(
                    HttpStatus.UNPROCESSABLE_ENTITY.value(),
                    HttpStatus.UNPROCESSABLE_ENTITY.getReasonPhrase(),
                    "Erro de validação nos campos informados",
                    OffsetDateTime.now(ZoneOffset.UTC),
                    violations
            );
        }

        public record FieldViolation(String field, String message) {
            public static FieldViolation of(String field, String message) {
                return new FieldViolation(field, message);
            }
        }
    }
}