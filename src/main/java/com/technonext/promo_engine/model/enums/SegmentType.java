package com.technonext.promo_engine.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum SegmentType {
    @JsonProperty("static") STATIC,
    @JsonProperty("dynamic") DYNAMIC,
    @JsonProperty("manual") MANUAL,
    @JsonProperty("points") POINTS
}