package com.technonext.promo_engine.model.entity;

import com.technonext.promo_engine.model.dto.response.DiscountRuleDto;
import com.technonext.promo_engine.model.entity.base.PublicIdEntity;
import com.technonext.promo_engine.model.enums.DiscountType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Entity
@Table(name = "discount_rules", schema = "promo")
@Data
@EqualsAndHashCode(callSuper = true)
public class DiscountRule extends PublicIdEntity {

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "discount_type", nullable = false, length = 20)
    private DiscountType discountType;

    @Column(name = "discount_value", nullable = false, precision = 10, scale = 2)
    private BigDecimal discountValue;

    @Column(name = "max_discount_cap", precision = 10, scale = 2)
    private BigDecimal maxDiscountCap;

    @Column(name = "min_fare_threshold", precision = 10, scale = 2)
    private BigDecimal minFareThreshold;

    @Column(name = "requires_promo", nullable = false)
    private Boolean requiresPromo = true;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;


    public DiscountRuleDto toDto() {
        return new DiscountRuleDto(
                this.name,
                this.discountType,
                this.discountValue,
                this.maxDiscountCap,
                this.minFareThreshold,
                this.requiresPromo
        );
    }

}
