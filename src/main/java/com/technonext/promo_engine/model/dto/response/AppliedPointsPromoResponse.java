package com.technonext.promo_engine.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppliedPointsPromoResponse {
    private String promoCode;
    private String campaignPid;
    private LocalDateTime usedAt;
    private LocalDateTime expiresAt;
}
