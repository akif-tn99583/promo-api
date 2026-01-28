package com.technonext.promo_engine.service;

import com.technonext.promo_engine.model.common.PaginatedResponse;
import com.technonext.promo_engine.model.dto.request.CampaignWithPointsFilterDTO;
import com.technonext.promo_engine.model.dto.request.PromoCampaignRequest;
import com.technonext.promo_engine.model.dto.response.CampaignsWithPoints;
import com.technonext.promo_engine.model.dto.response.PromoCampaignResponse;
import com.technonext.promo_engine.model.dto.response.UserServiceWiseRule;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PromoCampaignService {
    PromoCampaignResponse createOrUpdateCampaign(PromoCampaignRequest promoCampaignRequest);
    PromoCampaignResponse getCampaignByPid(String pid);
    PaginatedResponse<PromoCampaignResponse> getAllCampaigns(Pageable pageable);
    PaginatedResponse<CampaignsWithPoints> getAllCampaignsWithPoints(Pageable pageable);
    List<CampaignsWithPoints>getAllFilteredCampaignsWithPoints(List<CampaignWithPointsFilterDTO> filters);
}
