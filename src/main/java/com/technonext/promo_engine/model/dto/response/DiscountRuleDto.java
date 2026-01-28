package com.technonext.promo_engine.model.dto.response;

import com.technonext.promo_engine.model.enums.DiscountType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DiscountRuleDto {
    private String name;
    private DiscountType discountType;
    private BigDecimal discountValue;
    private BigDecimal maxDiscountCap;
    private BigDecimal minFareThreshold;
    private Boolean requiresPromoCode;
}
