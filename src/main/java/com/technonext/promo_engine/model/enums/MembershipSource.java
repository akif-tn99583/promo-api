package com.technonext.promo_engine.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum MembershipSource {
    @JsonProperty("automatic") AUTOMATIC,
    @JsonProperty("manual") MANUAL,
    @JsonProperty("imported") IMPORTED
}