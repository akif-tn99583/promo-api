package com.technonext.promo_engine.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.promo_engine.model.entity.ServiceClass;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetAvailablePromoReq {

    @JsonProperty("zone_info")
    private ZoneInfo zoneInfo;

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("calculate_on_type_only")
    private boolean calculateOnTypeOnly;

    @JsonProperty("trip_search_id")
    private String tripSearchId;

    @JsonProperty("services")
    private List<ServiceClass> services;
}
