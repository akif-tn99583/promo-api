package com.technonext.promo_engine.model.enums.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCategory {
    VALIDATION("Validation error"),
    BUSINESS("Business error"),
    TECHNICAL("Technical error"),
    SECURITY("Security error");

    private final String description;
}
