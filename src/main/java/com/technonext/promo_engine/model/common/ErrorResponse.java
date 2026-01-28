package com.technonext.promo_engine.model.common;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class ErrorResponse {
    private String path;
    private String entityName;

    private Map<String, String> fields;
}