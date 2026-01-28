package com.technonext.promo_engine.repository;

import com.technonext.promo_engine.model.dto.response.CampaignProjection;
import com.technonext.promo_engine.model.dto.response.ValidPromoCampaignProjection;
import com.technonext.promo_engine.model.entity.PromoCampaign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PromoCampaignRepository extends JpaRepository<PromoCampaign, Long>, PromoCampaignCustomRepository {

    @Query(value = """
            SELECT 
                pc.pid as campaignId,
                pc.name as campaignName,
                pc.description as description,
                pc.conditions as conditions,
                pc.promo_type as promoType,
                pc.end_date as expiryDate,
                dr.name as discountRuleName,
                dr.discount_type as discountType,
                dr.discount_value as discountValue,
                dr.max_discount_cap as maxDiscountCap,
                dr.min_fare_threshold as minFareThreshold,
                dr.requires_promo as requiresPromoCode,
                sc.id as serviceClassId,
                sc.normalized_name as normalizedName,
                sc.service_type as serviceType,
                sc.service_option as serviceOption,
                sc.schedule_type as scheduleType,
                sc.trip_type as tripType,
                sc.booking_type as bookingType,
                sc.service_category as serviceCategory,
                prc.code as promoCode
            FROM promo.promotion_campaigns pc
            INNER JOIN promo.discount_rules dr ON pc.discount_rule_pid = dr.pid
            INNER JOIN promo.campaign_allowed_services cas ON pc.pid = cas.campaign_pid
            INNER JOIN promo.service_class sc ON sc.id = cas.service_class_id
            INNER JOIN promo.promo_codes prc ON prc.campaign_pid = pc.pid
                AND prc.is_active = true 
                AND (prc.user_specific_id is null or prc.user_specific_id = :userId)
                AND prc.current_uses < prc.max_use
            WHERE 
                pc.status = 'ACTIVE'
                AND :currentDate BETWEEN pc.start_date AND pc.end_date
                AND (pc.target_segments IS NULL OR pc.target_segments && CAST(:userSegmentPids AS varchar[]))
                AND (sc.normalized_name = 'all' OR sc.id IN (:serviceClassIds))
                AND (pc.budget_limit IS NULL OR pc.current_spend < pc.budget_limit)
                AND (pc.max_total_uses IS NULL OR pc.current_total_uses < pc.max_total_uses)
                AND (:blackListedCampaignPids IS NULL OR pc.pid NOT IN (:blackListedCampaignPids))
                AND (pc.time_slot = 'ALL_DAY' OR :currentTime BETWEEN pc.daily_start_time AND pc.daily_end_time)
            AND (pc.max_uses_per_user IS NULL OR 
                (SELECT COUNT(*) FROM promo.promotion_usage pu
                WHERE pu.user_id = :userId
                AND pu.campaign_pid = pc.pid
                AND pu.promo_code_pid = prc.pid) < pc.max_uses_per_user)
                AND (
                    :pickupZone IS NULL OR (
                        (pc.target_pick_up_zones IS NULL OR :pickupZone = ANY(SELECT jsonb_array_elements_text(pc.target_pick_up_zones)))
                        AND (pc.excluded_pick_up_zones IS NULL OR :pickupZone != ALL(SELECT jsonb_array_elements_text(pc.excluded_pick_up_zones)))
                    )
                )
                AND (
                    :dropoffZone IS NULL OR (
                        (pc.target_drop_off_zones IS NULL OR :dropoffZone = ANY(SELECT jsonb_array_elements_text(pc.target_drop_off_zones)))
                        AND (pc.excluded_drop_off_zones IS NULL OR :dropoffZone != ALL(SELECT jsonb_array_elements_text(pc.excluded_drop_off_zones)))
                    )
                )
            """, nativeQuery = true)
    List<CampaignProjection> findEligibleCampaignsNative(@Param("serviceClassIds") List<Long> serviceClassIds,
                                                         @Param("userSegmentPids") String[] userSegmentPids,
                                                         @Param("blackListedCampaignPids") List<String> blackListedCampaignPids,
                                                         @Param("userId") String userId,
                                                         @Param("currentTime") LocalTime currentTime,
                                                         @Param("currentDate") LocalDate currentDate,
                                                         @Param("pickupZone") String pickupZone,
                                                         @Param("dropoffZone") String dropoffZone);

    @Modifying
    @Query("UPDATE PromoCampaign c SET c.currentSpend = c.currentSpend + :discountAmount WHERE c.pid = :campaignPid")
    void incrementCurrentSpend(@Param("campaignPid") String campaignPid, @Param("discountAmount") BigDecimal discountAmount);

    @Query(value = """
    SELECT pc.pid AS promo_code_pid,
           pc.code AS promo_code,
           pc.is_active AS promo_code_active,
           c.pid AS campaign_pid,
           c.name AS campaign_name,
           c.status AS campaign_status,
           c.start_date AS campaign_start_date,
           c.end_date AS campaign_end_date,
           c.min_user_age_days,
           c.max_user_lifetime_trips,
           c.max_uses_per_user,
           c.max_uses_per_day
    FROM promo.promo_codes pc
             JOIN promo.promotion_campaigns c
                  ON c.pid = pc.campaign_pid
                     AND pc.is_active = true
                     AND c.status = 'ACTIVE'
                     AND c.pid = :campaignPid
                     AND (pc.user_specific_id IS NULL OR pc.user_specific_id = :userId)
    WHERE pc.code = :promoCode
      AND :currentDate BETWEEN c.start_date AND c.end_date
      AND (c.time_slot = 'ALL_DAY' OR :currentTime BETWEEN c.daily_start_time AND c.daily_end_time)
      AND (:blacklistCampaignIds IS NULL OR c.pid NOT IN (:blacklistCampaignIds))
      AND (c.target_segments IS NULL OR c.target_segments && CAST(:userSegmentPids AS varchar[]))
      AND (c.max_uses_per_user IS NULL OR 
           (SELECT COUNT(*) FROM promo.promotion_usage pu
            WHERE pu.user_id = :userId
              AND pu.campaign_pid = c.pid
              AND pu.promo_code_pid = pc.pid) < c.max_uses_per_user)
      AND (c.max_uses_per_day IS NULL OR 
           (SELECT COUNT(*) FROM promo.promotion_usage pu
            WHERE pu.user_id = :userId
              AND pu.campaign_pid = c.pid
              AND pu.promo_code_pid = pc.pid
              AND DATE(pu.applied_at) = :currentDate) < c.max_uses_per_day)
    """, nativeQuery = true)
    ValidPromoCampaignProjection findPromoWithUsage(
            @Param("promoCode") String promoCode,
            @Param("campaignPid") String campaignPid,
            @Param("userId") String userId,
            @Param("blacklistCampaignIds") List<String> blacklistCampaignIds,
            @Param("userSegmentPids") String[] userSegmentPids,
            @Param("currentTime") LocalTime currentTime,
            @Param("currentDate") LocalDate currentDate
    );

    @Query(value = """
        SELECT 
            pc.pid as campaignId,
            pc.name as campaignName,
            pc.description as description,
            pc.conditions as conditions,
            pc.promo_type as promoType,
            pc.end_date as expiryDate,
            pc.image_url as imageUrl,
            pc.short_text as shortText,
            dr.name as discountRuleName,
            dr.discount_type as discountType,
            dr.discount_value as discountValue,
            dr.max_discount_cap as maxDiscountCap,
            dr.min_fare_threshold as minFareThreshold,
            dr.requires_promo as requiresPromoCode,
            sc.service_type as serviceType,
            sc.service_option as serviceOption,
            prc.code as promoCode
        FROM promo.promotion_campaigns pc
        INNER JOIN promo.discount_rules dr ON pc.discount_rule_pid = dr.pid
        INNER JOIN promo.campaign_allowed_services cas ON pc.pid = cas.campaign_pid
        INNER JOIN promo.service_class sc ON sc.id = cas.service_class_id
        INNER JOIN promo.promo_codes prc ON prc.campaign_pid = pc.pid
            AND prc.is_active = true
            AND (prc.user_specific_id is null or prc.user_specific_id = :userId)
            AND prc.current_uses < prc.max_use
        WHERE 
            pc.status = 'ACTIVE'
            AND :currentDate BETWEEN pc.start_date AND pc.end_date
            AND (pc.target_segments IS NULL OR pc.target_segments && :userSegments)
            AND (pc.budget_limit IS NULL OR pc.current_spend < pc.budget_limit)
            AND (pc.max_total_uses IS NULL OR pc.current_total_uses < pc.max_total_uses)
            AND (:blackListedCampaignIds IS NULL OR pc.pid NOT IN (:blackListedCampaignIds))
            AND (pc.time_slot = 'ALL_DAY' OR :currentTime BETWEEN pc.daily_start_time AND pc.daily_end_time)
        AND (pc.max_uses_per_user IS NULL OR 
           (SELECT COUNT(*) FROM promo.promotion_usage pu
            WHERE pu.user_id = :userId
              AND pu.campaign_pid = pc.pid
              AND pu.promo_code_pid = prc.pid) < pc.max_uses_per_user)
        GROUP BY pc.pid, pc.name, pc.description, pc.conditions, pc.promo_type, pc.end_date, pc.image_url, pc.short_text, dr.name, dr.discount_type, dr.discount_value,
                 dr.max_discount_cap, dr.min_fare_threshold, dr.requires_promo,
                 sc.service_type, sc.service_option, prc.code
        """, nativeQuery = true)
    List<CampaignProjection> findEligibleCampaignsNativeForUser(@Param("userSegments") String[] userSegments,
                                                                @Param("blackListedCampaignIds") List<String> blackListedCampaignIds,
                                                                @Param("userId") String userId,
                                                                @Param("currentTime") LocalTime currentTime,
                                                                @Param("currentDate") LocalDate currentDate);

    Optional<PromoCampaign> findByPid(String campaignPid);

    @Query(value = """
        SELECT 
            pc.pid as campaignId,
            pc.name as campaignName,
            pc.description as description,
            pc.conditions as conditions,
            pc.promo_type as promoType,
            pc.end_date as expiryDate,
            pc.image_url as imageUrl,
            pc.short_text as shortText,
            pc.required_points as requiredPoints,
            dr.name as discountRuleName,
            dr.discount_type as discountType,
            dr.discount_value as discountValue,
            dr.max_discount_cap as maxDiscountCap,
            dr.min_fare_threshold as minFareThreshold,
            dr.requires_promo as requiresPromoCode,
            sc.service_type as serviceType,
            sc.service_option as serviceOption,
            prc.code as promoCode
        FROM promo.promotion_campaigns pc
        INNER JOIN promo.discount_rules dr ON pc.discount_rule_pid = dr.pid
        INNER JOIN promo.campaign_allowed_services cas ON pc.pid = cas.campaign_pid
        INNER JOIN promo.service_class sc ON sc.id = cas.service_class_id
        INNER JOIN promo.promo_codes prc ON prc.campaign_pid = pc.pid
            AND prc.is_active = true
            AND prc.current_uses < prc.max_use
        WHERE 
            pc.status = 'ACTIVE'
            AND :currentDate BETWEEN pc.start_date AND pc.end_date
            AND (pc.budget_limit IS NULL OR pc.current_spend < pc.budget_limit)
            AND (pc.max_total_uses IS NULL OR pc.current_total_uses < pc.max_total_uses)
            AND (pc.required_points IS NOT NULL AND pc.required_points > 0)

        GROUP BY pc.pid, pc.name, pc.description, pc.conditions, pc.promo_type, pc.end_date, pc.image_url, pc.short_text, pc.required_points, dr.name, dr.discount_type, dr.discount_value,
                 dr.max_discount_cap, dr.min_fare_threshold, dr.requires_promo,
                 sc.service_type, sc.service_option, prc.code
        """, nativeQuery = true)
    List<CampaignProjection> findEligibleCampaignsNativeWithPoints(@Param("currentDate") LocalDateTime currentDate);

    @Modifying
    @Query("UPDATE PromoCampaign c SET c.currentTotalUses = c.currentTotalUses + 1 WHERE c.pid = :campaignPid")
    void incrementCurrentTotalUses(@Param("campaignPid") String campaignPid);

    @Query("SELECT c FROM PromoCampaign c JOIN c.promoCodes p WHERE p.pid = :pid")
    PromoCampaign findCampaignByPromoCode(String pid);
}