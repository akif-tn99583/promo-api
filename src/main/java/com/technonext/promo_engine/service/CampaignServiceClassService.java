package com.technonext.promo_engine.service;

import com.technonext.promo_engine.model.dto.response.CampaignServiceClassResponse;

import java.util.List;

public interface CampaignServiceClassService {
    List<CampaignServiceClassResponse> getAllServiceClasses();
}
