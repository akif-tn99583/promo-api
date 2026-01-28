package com.technonext.promo_engine.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ValidatePromoRequest {
    @NotBlank
    private String code;

    @NotBlank
    private String userId;

    @NotNull
    private String campaignPid;
}
