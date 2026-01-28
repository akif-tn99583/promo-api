package com.technonext.promo_engine.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum UsageStatus {
    @JsonProperty("applied") APPLIED,
    @JsonProperty("redeemed") REDEEMED,
    @JsonProperty("refunded") REFUNDED,
    @JsonProperty("disputed") DISPUTED
}