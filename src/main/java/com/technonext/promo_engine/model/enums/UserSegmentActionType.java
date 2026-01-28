package com.technonext.promo_engine.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum UserSegmentActionType {
    @JsonProperty("assign") ASSIGN,
    @JsonProperty("remove") REMOVE
}
