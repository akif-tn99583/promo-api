package com.technonext.promo_engine.model.entity;

import com.technonext.promo_engine.model.entity.base.PublicIdEntity;
import com.technonext.promo_engine.model.enums.UsageStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "promotion_usage", indexes = {
        @Index(name = "idx_usage_user_status", columnList = "user_id, status"),
        @Index(name = "idx_usage_campaign_time", columnList = "campaign_pid, appliedAt"),
        @Index(name = "idx_usage_date", columnList = "appliedAt"),
        @Index(name = "idx_usage_trip", columnList = "tripId")
}, schema = "promo")
@Data
@EqualsAndHashCode(callSuper = true)
public class PromoUsage extends PublicIdEntity {

    private String tripRequestId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_pid", nullable = false, referencedColumnName = "pid")
    @ToString.Exclude
    private PromoCampaign campaign;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "promo_code_pid", referencedColumnName = "pid")
    @ToString.Exclude
    private PromoCode promoCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "user_id", nullable = false)
    @ToString.Exclude
    private Users user;

    @Column(name = "trip_id")
    private String tripId;

    // Financial details
    @Column(name = "original_fare", nullable = false, precision = 10, scale = 2)
    private BigDecimal originalFare;

    @Column(name = "discount_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal discountAmount;

    @Column(name = "final_fare", nullable = false, precision = 10, scale = 2)
    private BigDecimal finalFare;

    // Trip context
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @Column(name = "vehicle_type", length = 50)
    private String vehicleType;

    @Column(name = "pickup_zone", length = 100)
    private String pickupZone;

    @Column(name = "dropoff_zone", length = 100)
    private String dropoffZone;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "route_distance_km", precision = 8, scale = 2)
    private BigDecimal routeDistanceKm;

    @Column(name = "trip_duration_minutes")
    private Integer tripDurationMinutes;

    // User context at time of usage
    @Column(name = "user_segment_at_time", length = 50)
    private String userSegmentAtTime;

    @Column(name = "user_lifetime_trips_at_time")
    private Integer userLifetimeTripsAtTime;

    // Status tracking
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private UsageStatus status = UsageStatus.APPLIED;

    @Column(name = "applied_at", nullable = false)
    private LocalDateTime appliedAt = LocalDateTime.now();

    @Column(name = "redeemed_at")
    private LocalDateTime redeemedAt;

    @Column(name = "refunded_at")
    private LocalDateTime refundedAt;

    @Column(name = "refund_reason", columnDefinition = "TEXT")
    private String refundReason;

}
