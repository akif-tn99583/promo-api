package com.technonext.promo_engine.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.technonext.promo_engine.model.entity.base.PublicIdEntity;
import com.technonext.promo_engine.model.enums.CampaignStatus;
import com.technonext.promo_engine.model.enums.PromoType;
import com.technonext.promo_engine.model.enums.TimeSlot;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = "promotion_campaigns", indexes = {
        @Index(name = "idx_campaigns_status", columnList = "status"),
        @Index(name = "idx_campaigns_dates", columnList = "startDate, endDate"),
        @Index(name = "idx_campaigns_creator", columnList = "createdBy")
}, schema = "promo")
@Data
@EqualsAndHashCode(callSuper = true)
public class PromoCampaign extends PublicIdEntity {

    @Column(name = "code", unique = true, length = 20)
    private String code;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "conditions", columnDefinition = "varchar[]")
    private String[] conditions;

    @Column(name = "image_url", columnDefinition = "TEXT")
    private String imageUrl;

    @Column(name = "short_text", columnDefinition = "TEXT")
    private String shortText;

    @Enumerated(EnumType.STRING)
    @Column(name = "promo_type", nullable = false, length = 50)
    private PromoType promoType;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "campaign_allowed_services",
            schema = "promo",
            joinColumns = @JoinColumn(name = "campaign_pid", referencedColumnName = "pid"),
            inverseJoinColumns = @JoinColumn(name = "service_class_id")
    )
    private List<ServiceClass> allowedServices;

    @Column(name = "priority", nullable = false)
    private Integer priority = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private CampaignStatus status = CampaignStatus.DRAFT;

    // Timing
    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDateTime endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "time_slot")
    private TimeSlot timeSlot;

    @Column(name = "daily_start_time")
    private LocalTime dailyStartTime;

    @Column(name = "daily_end_time")
    private LocalTime dailyEndTime;

    @Column(name = "timezone", length = 50)
    private String timezone = "UTC";

    // Targeting
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "target_segments", columnDefinition = "varchar[]")
    private String[] targetSegments;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "target_cities", columnDefinition = "varchar[]")
    private String[] targetCities;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "target_vehicle_types", columnDefinition = "varchar[]")
    private String[] targetVehicleTypes;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "target_pick_up_zones", columnDefinition = "jsonb")
    private String[] targetPickUpZones;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "target_drop_off_zones", columnDefinition = "jsonb")
    private String[] targetDropOffZones;

    // NEW - Add these to PromoCampaign.java
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "excluded_pick_up_zones", columnDefinition = "jsonb")
    private String[] excludedPickUpZones;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "excluded_drop_off_zones", columnDefinition = "jsonb")
    private String[] excludedDropOffZones;

    // Discount rule reference
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "discount_rule_pid", nullable = false, referencedColumnName = "pid")
    @ToString.Exclude
    private DiscountRule discountRule;

    // Usage limits
    @Column(name = "max_uses_per_user", nullable = false)
    private Integer maxUsesPerUser = 1;

    @Column(name = "max_uses_per_day")
    private Integer maxUsesPerDay;

    @Column(name = "max_total_uses")
    private Integer maxTotalUses;

    @Column(name = "current_total_uses", nullable = false)
    private Integer currentTotalUses = 0;

    @Column(name = "special_conditions", columnDefinition = "TEXT")
    private String specialConditions;

    // Payment constraints
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "allowed_payment_methods", columnDefinition = "varchar[]")
    private String[] allowedPaymentMethods;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "excluded_payment_methods", columnDefinition = "varchar[]")
    private String[] excludedPaymentMethods;

    @Column(name = "min_user_age_days")
    private Integer minUserAgeDays;

    @Column(name = "max_user_lifetime_trips")
    private Integer maxUserLifetimeTrips;

    // Campaign relationships
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "stackable_with_campaigns", columnDefinition = "bigint[]")
    private Long[] stackableWithCampaigns;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "mutually_exclusive_campaigns", columnDefinition = "bigint[]")
    private Long[] mutuallyExclusiveCampaigns;

    // Budget controls
    @Column(name = "budget_limit", precision = 12, scale = 2)
    private BigDecimal budgetLimit;

    @Column(name = "current_spend", precision = 12, scale = 2, nullable = false)
    private BigDecimal currentSpend = BigDecimal.ZERO;

    @Column(name = "cost_per_acquisition_target", precision = 10, scale = 2)
    private BigDecimal costPerAcquisitionTarget;

    @Column(name = "approved_by")
    private Long approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    // Relationships
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_pid", referencedColumnName = "pid")
    @JsonIgnore
    @ToString.Exclude
    private List<PromoCode> promoCodes;

    @Column(name = "is_purchasable")
    private Boolean isPurchasable = false;

    @Column(name = "required_points")
    private Integer requiredPoints;

}
