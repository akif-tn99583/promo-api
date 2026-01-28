package com.technonext.promo_engine.model.dto.response;

import com.technonext.promo_engine.model.enums.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CampaignEligibilityDto {

    // Campaign fields
    private String campaignId;
    private String campaignName;
    private String description;
    private String[] conditions;
    private PromoType promoType;
    private LocalDateTime expiryDate;
    private String imageUrl;
    private String shortText;
    private Integer requiredPoints;


    // Discount rule fields
    private String discountRuleName;
    private DiscountType discountType;
    private BigDecimal discountValue;
    private BigDecimal maxDiscountCap;
    private BigDecimal minFareThreshold;
    private Boolean requiresPromoCode;

    // Service class fields
    private Long serviceClassId;
    private String normalizedName; // Added for clarity
    private ServiceType serviceType;
    private ServiceOption serviceOption;
    private ScheduleType scheduleType;    // Added
    private TripType tripType;            // Added
    private BookingType bookingType;      // Added
    private ServiceCategory serviceCategory; // Added

    // Promo code fields
    private String promoCode;
}