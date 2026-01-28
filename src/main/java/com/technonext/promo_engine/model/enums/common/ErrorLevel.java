package com.technonext.promo_engine.model.enums.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorLevel {
    INFO("Informational message"),
    WARN("Warning message"),
    ERROR("Error message"),
    FATAL("Fatal error");

    private final String description;
}
