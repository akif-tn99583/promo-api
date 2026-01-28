package com.technonext.promo_engine.repository;

import com.technonext.promo_engine.model.dto.response.CampaignEligibilityDto;
import com.technonext.promo_engine.model.entity.PromoCampaign;

import java.util.List;

public interface PromoCampaignCustomRepository {
    List<CampaignEligibilityDto> findEligibleCampaignsQueryDsl(List<Long> serviceClassIds);
    PromoCampaign findPromoCampaignByCodeDsl(String promoCode, String userId, String campaignId);
}