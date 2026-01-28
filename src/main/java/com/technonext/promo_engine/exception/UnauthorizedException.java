package com.technonext.promo_engine.exception;

import lombok.Getter;

@Getter
public class UnauthorizedException extends CommonException {
    public UnauthorizedException(String errorCode, String message) {
        super(message, errorCode);
    }
}