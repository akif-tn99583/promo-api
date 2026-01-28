package com.technonext.promo_engine.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum BlacklistType {
    @JsonProperty("campaign_specific") CAMPAIGN_SPECIFIC,
    @JsonProperty("global") GLOBAL,
    @JsonProperty("temporary") TEMPORARY
}