package com.technonext.promo_engine.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ExistBlackListRequest {
    @NotNull
    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("campaign_pid")
    private String campaignPid;
}
