package com.technonext.promo_engine.repository;

import com.technonext.promo_engine.model.entity.PromoUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PromoUsageRepository extends JpaRepository<PromoUsage, Long> {
    long countByUser_UserIdAndCampaignId(String userId, Long id);
    List<PromoUsage> findByUser_UserIdAndCampaignId(String userId, Long id);

    List<PromoUsage> findAllByPromoCodePid(String promoCodePid);
}
