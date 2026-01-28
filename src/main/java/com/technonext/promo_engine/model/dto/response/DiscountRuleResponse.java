package com.technonext.promo_engine.model.dto.response;

import com.technonext.promo_engine.model.enums.DiscountType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
public class DiscountRuleResponse {
    private Long id;
    private String pid;
    private String name;
    private DiscountType discountType;
    private BigDecimal discountValue;
    private BigDecimal maxDiscountCap;
    private BigDecimal minFareThreshold;
    private Boolean requiresPromo;
    private Boolean isActive;
    private Instant createdAt;
    private String createdBy;
}
