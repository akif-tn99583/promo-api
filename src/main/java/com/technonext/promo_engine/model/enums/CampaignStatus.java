package com.technonext.promo_engine.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum CampaignStatus {
    @JsonProperty("draft") DRAFT,
    @JsonProperty("scheduled") SCHEDULED,
    @JsonProperty("active") ACTIVE,
    @JsonProperty("paused") PAUSED,
    @JsonProperty("ended") ENDED,
    @JsonProperty("expired") EXPIRED
}