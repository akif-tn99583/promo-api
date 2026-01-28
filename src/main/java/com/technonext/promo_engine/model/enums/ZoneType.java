package com.technonext.promo_engine.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum ZoneType {
    @JsonProperty("pick_up") PICK_UP,
    @JsonProperty("drop_off") DROP_OFF,
    @JsonProperty("any") ANY
}