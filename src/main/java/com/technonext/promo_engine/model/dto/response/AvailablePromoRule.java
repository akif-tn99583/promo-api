package com.technonext.promo_engine.model.dto.response;

import com.technonext.promo_engine.model.enums.PromoType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AvailablePromoRule {
    private String campaignId;
    private String campaignName;
    private String description;
    private String[] conditions;
    private String promoCode;
    private PromoType promoType;
    private String discountDisplay;
    private LocalDateTime expiryDate;
    private DiscountRuleDto discountRuleDto;
    private String imageUrl;
    private String shortText;
}
