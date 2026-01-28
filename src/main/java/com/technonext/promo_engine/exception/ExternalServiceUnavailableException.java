package com.technonext.promo_engine.exception;

import lombok.Getter;

@Getter
public class ExternalServiceUnavailableException extends CommonException {
    public ExternalServiceUnavailableException(String errorCode, String message) {
        super(message, errorCode);
    }
}

