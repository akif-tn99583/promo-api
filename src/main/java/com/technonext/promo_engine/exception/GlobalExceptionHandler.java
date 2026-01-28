package com.technonext.promo_engine.exception;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.promo_engine.model.common.ApiResponse;
import com.technonext.promo_engine.model.common.ErrorResponse;
import com.technonext.promo_engine.model.common.MetaData;

import com.technonext.promo_engine.util.DateTimeUtils;
import com.technonext.promo_engine.util.statusdictionary.GlobalErrorStatusDictionary;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
@Log4j2
public class GlobalExceptionHandler {

    // Validation errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidationException(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        Object targetObject = ex.getBindingResult().getTarget();
        Class<?> targetClass = targetObject != null ? targetObject.getClass() : null;

        Map<String, String> validationErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        fieldError -> resolveJsonFieldName(targetClass, fieldError.getField()),
                        FieldError::getDefaultMessage
                ));

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                GlobalErrorStatusDictionary.VALIDATION_ERROR.getMessage(),
                GlobalErrorStatusDictionary.VALIDATION_ERROR.getStatusCode(),
                request.getRequestURI(),
                validationErrors,
                null
        );
    }

    // Entity not found
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleEntityNotFoundException(
            EntityNotFoundException ex, HttpServletRequest request) {

        log.warn("Entity not found: {}", ex.getMessage());

        return buildErrorResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                GlobalErrorStatusDictionary.DATA_NOT_FOUND.getStatusCode(),
                request.getRequestURI(),
                null,
                null
        );
    }

    // Illegal arguments
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalArgumentException(
            IllegalArgumentException ex, HttpServletRequest request) {

        log.warn("Invalid argument: {}", ex.getMessage());

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                GlobalErrorStatusDictionary.INVALID_ARGUMENT.getStatusCode(),
                request.getRequestURI(),
                null,
                null
        );
    }

    // BadRequestAlertException
    @ExceptionHandler(BadRequestAlertException.class)
    public ResponseEntity<ApiResponse<Object>> handleBadRequestAlertException(
            BadRequestAlertException ex, HttpServletRequest request) {

        log.warn("Bad request: {} | Entity: {} | Key: {}", ex.getMessage(), ex.getEntityName(), ex.getErrorKey());

        return buildErrorResponse(
                ex.getStatus(),
                ex.getMessage(),
                ex.getErrorKey(),
                request.getRequestURI(),
                null,
                ex.getEntityName()
        );
    }

    // General unexpected exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGeneralException(
            Exception ex, HttpServletRequest request) {

        log.error("Unexpected error: {}", ex.getMessage(), ex);

        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getMessage(),
                GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getStatusCode(),
                request.getRequestURI(),
                null,
                null
        );
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<Object> handleUnauthorized(UnauthorizedException ex) {
        log.error("Unauthorized exception: {}", ex.getMessage(), ex);
        ApiResponse<String> apiResponse = ApiResponse.<String>builder()
                .status(ex.getErrorCode())
                .message(ex.getMessage())
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build();
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(apiResponse);
    }

    @ExceptionHandler(ExternalServiceUnavailableException.class)
    public ResponseEntity<ApiResponse<Void>> handleExternalServiceUnavailable(ExternalServiceUnavailableException ex) {
        log.error("Service Unavailable: {}", ex.getMessage(), ex);
        ApiResponse<Void> apiResponse = ApiResponse.<Void>builder()
                .status(ex.getErrorCode())
                .message(ex.getMessage())
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build();
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(apiResponse);
    }

    // Helper to build error response
    private ResponseEntity<ApiResponse<Object>> buildErrorResponse(
            HttpStatus status,
            String message,
            String errorKey,
            String path,
            Map<String, String> errors,
            String entityName) {

        ErrorResponse errorResponse = (errors != null || entityName != null) ?
                ErrorResponse.builder()
                        .fields(errors)
                        .entityName(entityName)
                        .path(path)
                        .build()
                : null;

        return ResponseEntity.status(status)
                .body(ApiResponse.builder()
                        .status(errorKey)
                        .message(message)
                        .data(Collections.emptyList())
                        .errors(errorResponse)
                        .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                        .build());
    }

    // Resolve JSON property names for validation errors
    private String resolveJsonFieldName(Class<?> clazz, String fieldName) {
        if (clazz == null) return fieldName;
        try {
            Field field = clazz.getDeclaredField(fieldName);
            JsonProperty jsonProperty = field.getAnnotation(JsonProperty.class);
            return (jsonProperty != null) ? jsonProperty.value() : fieldName;
        } catch (NoSuchFieldException e) {
            return fieldName;
        }
    }

    @ExceptionHandler(NotFoundException.class)
    private ResponseEntity<ApiResponse<String>> handleGlobalException(NotFoundException ex) {
        log.error("Resource not found exception occurred: {}", ex.getMessage(), ex);
        ApiResponse<String> apiResponse = ApiResponse.<String>builder()
                .status(ex.getErrorCode())
                .message(ex.getMessage())
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiResponse);
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<Object> handleForbidden(ForbiddenException ex) {
        log.error("Forbidden exception: {}", ex.getMessage(), ex);
        ApiResponse<String> apiResponse = ApiResponse.<String>builder()
                .status(ex.getErrorCode())
                .message(ex.getMessage())
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build();
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(apiResponse);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleDataIntegrityViolationException(
            DataIntegrityViolationException ex, HttpServletRequest request) {

        log.warn("Database constraint violation: {}", ex.getMostSpecificCause().getMessage());

        String message = "Database constraint violation";
        String detailedMessage = ex.getMostSpecificCause().getMessage();

        // Custom logic: detect the exact constraint problem
        if (detailedMessage.contains("null value in column")) {
            message = "Required field is missing";
        } else if (detailedMessage.contains("duplicate key value")) {
            message = "Duplicate record violates unique constraint";
        }

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                message,
                GlobalErrorStatusDictionary.DATA_SAVE_FAILED.getStatusCode(),
                request.getRequestURI(),
                Map.of("database", detailedMessage),
                null
        );
    }
}
