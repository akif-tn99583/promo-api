package com.technonext.promo_engine.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum CodeType {
    @JsonProperty("manual") MANUAL,
    @JsonProperty("generated") GENERATED,
    @JsonProperty("imported") IMPORTED
}