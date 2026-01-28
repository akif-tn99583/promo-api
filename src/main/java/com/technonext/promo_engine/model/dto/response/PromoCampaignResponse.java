package com.technonext.promo_engine.model.dto.response;

import com.technonext.promo_engine.model.enums.PromoType;
import com.technonext.promo_engine.model.enums.TimeSlot;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PromoCampaignResponse {

    private Long campaignId;
    private String campaignPid;
    private String code;
    private String name;
    private String description;
    private PromoType promoType;
    private String imageUrl;
    private String shortText;
    private String[] targetSegments;
    private String[] targetCities;
    private String discountRulePid;
    private Integer priority;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private TimeSlot timeSlot;
    private LocalTime customStartTime; // Only used when timeSlotType = CUSTOM
    private LocalTime customEndTime;   // Only used when timeSlotType = CUSTOM
    private String timezone;
    private String[] targetVehicleTypes;
    private String[] targetPickUpZones;
    private String[] targetDropOffZones;
    private Integer maxUsesPerUser;
    private Integer maxUsesPerDay;
    private Integer maxTotalUses;
    private String[] allowedPaymentMethods;
    private String[] excludedPaymentMethods;
    private Integer minUserAgeDays;
    private Integer maxUserLifetimeTrips;
    private Long[] stackableWithCampaigns;
    private Long[] mutuallyExclusiveCampaigns;
    private BigDecimal budgetLimit;
    private BigDecimal currentSpend;
    private BigDecimal costPerAcquisitionTarget;
    private Long approvedBy;
    private LocalDateTime approvedAt;
    private String specialConditions;
    private String[] conditions;
    private List<Long> allowedServices;
    private String status;
    private List<String> promoCodePids;
    private Boolean isPurchasable;
    private Integer requiredPoints;
}
