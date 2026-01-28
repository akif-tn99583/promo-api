package com.technonext.promo_engine.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ApplyPromoResponse {
    @JsonProperty("campaign_pid")
    private String campaignPid;

    @JsonProperty("promo_code")
    private String promoCode;

    @JsonProperty("discount_amount")
    private BigDecimal discountAmount;

    @JsonProperty("discount_rule_dto")
    private DiscountRuleDto discountRuleDto;
}
