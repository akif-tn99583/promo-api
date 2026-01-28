package com.technonext.promo_engine.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum PromoType {
    @JsonProperty("promo_code") PROMO_CODE,
    @JsonProperty("backend") BACKEND,
    @JsonProperty("cashback") CASHBACK,
    @JsonProperty("loyalty") LOYALTY,
    @JsonProperty("referral") REFERRAL
}