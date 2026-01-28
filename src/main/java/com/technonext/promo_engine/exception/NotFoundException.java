package com.technonext.promo_engine.exception;

import lombok.Getter;

@Getter
public class NotFoundException extends CommonException {
    public NotFoundException(String errorCode, String message) {
        super(message, errorCode);
    }
}
