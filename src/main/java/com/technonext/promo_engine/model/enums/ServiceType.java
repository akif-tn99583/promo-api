package com.technonext.promo_engine.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum ServiceType {
    @JsonProperty("car") CAR,
    @JsonProperty("bike") BIKE,
    @JsonProperty("cng") CNG,
    @JsonProperty("walker") WALKER,
    @JsonProperty("cyclist") CYCLIST
}