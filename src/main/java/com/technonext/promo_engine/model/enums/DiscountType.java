package com.technonext.promo_engine.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum DiscountType {
    @JsonProperty("flat") FLAT,
    @JsonProperty("percentage") PERCENTAGE,
    @JsonProperty("free_ride") FREE_RIDE
}