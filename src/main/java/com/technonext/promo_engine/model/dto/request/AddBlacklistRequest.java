package com.technonext.promo_engine.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.opencsv.bean.CsvBindByName;
import com.technonext.promo_engine.model.enums.BlacklistType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;


@Getter
@Setter
public class AddBlacklistRequest {
    @NotNull
    @CsvBindByName(column = "userId")
    @JsonProperty("user_id")
    private String userId;

    @CsvBindByName(column = "campaignPid")
    @JsonProperty("campaign_pid")
    private String campaignPid;

    @NotNull
    @CsvBindByName(column = "reason")
    @JsonProperty("reason")
    private String reason;

    @CsvBindByName(column = "isActive")
    @JsonProperty("is_active")
    private Boolean isActive = true;

    @CsvBindByName(column = "expiresAt")
    @JsonProperty("expires_at")
    private LocalDateTime expiresAt;

    @CsvBindByName(column = "blacklistType")
    @JsonProperty("blacklist_type")
    private BlacklistType blacklistType;
}
