package com.technonext.promo_engine.model.dto.request;

import com.technonext.promo_engine.model.enums.CampaignStatus;
import com.technonext.promo_engine.model.enums.PromoType;
import com.technonext.promo_engine.model.enums.TimeSlot;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Data
public class PromoCampaignRequest {

    @NotNull(message = "Cannot be Null")
    private String code;

    @NotNull(message = "Name is mandatory")
    private String name;

    private String description;

    private String imageUrl;

    private String shortText;

    @NotNull(message = "PromoType is mandatory")
    private PromoType promoType;

    private String[] targetSegmentPids;

    private String[] targetCities;

    @NotNull(message = "Discount Rule PID is mandatory")
    private String discountRulePid;

    private Integer priority;

    @NotNull(message = "Start Date is mandatory")
    private LocalDateTime startDate;

    @NotNull(message = "End Date is mandatory")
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

    private List<Long> allowedServices;

    @NotNull(message = "Promo Code is mandatory")
    private List<String> promoCodePids;

    private CampaignStatus status;

    private String specialConditions;

    private String campaignPid;

    private String[] conditions;

    private Boolean isPurchasable = false;

    private Integer requiredPoints;
}
