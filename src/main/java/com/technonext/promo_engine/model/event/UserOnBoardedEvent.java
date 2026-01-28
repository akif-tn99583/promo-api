package com.technonext.promo_engine.model.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserOnBoardedEvent {

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("mobile_number")
    private String phone;

    @JsonProperty("full_name")
    private String fullName;

    @JsonProperty("lifetime_trips")
    private Integer lifetimeTrips;

    @JsonProperty("last_trip_date")
    private LocalDateTime lastTripDate;

    @JsonProperty("is_corporate")
    private Boolean isCorporate;
}

