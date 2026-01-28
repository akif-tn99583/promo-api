package com.technonext.promo_engine.model.dto.request;

import com.technonext.promo_engine.model.enums.DiscountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DiscountRuleRequest {
    @NotBlank
    private String name;

    @NotNull
    private DiscountType discountType;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal discountValue;

    @DecimalMin("0.0")
    private BigDecimal maxDiscountCap;

    @DecimalMin("0.0")
    private BigDecimal minFareThreshold;

    private Boolean requiresPromo = true;
}
