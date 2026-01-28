package com.technonext.promo_engine.model.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PromoRedeemResponse {
    private String promoCode;
    private String campaignPid;
    private Boolean success;
}
