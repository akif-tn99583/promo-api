package com.technonext.promo_engine.model.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PromoRedeemRequest {
    @NotNull
    private String campaignPid;
    @NotNull
    private String promoCode;
}
