package com.technonext.promo_engine.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class BadRequestAlertException extends RuntimeException {
    private final HttpStatus status;
    private final String errorKey;
    private final String entityName;

    public BadRequestAlertException(String message, String entityName, String errorKey) {
        super(message);
        this.status = HttpStatus.BAD_REQUEST;
        this.errorKey = errorKey;
        this.entityName = entityName;
    }

    public BadRequestAlertException(HttpStatus status, String message, String entityName, String errorKey) {
        super(message);
        this.status = status;
        this.errorKey = errorKey;
        this.entityName = entityName;
    }
}