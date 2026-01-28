package com.technonext.promo_engine.service;

import com.technonext.promo_engine.model.common.PaginatedResponse;
import com.technonext.promo_engine.model.dto.request.*;
import com.technonext.promo_engine.model.dto.response.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PromoUsageService {
    GetAvailablePromoRes getServiceWiseAvailablePromo(@Valid GetAvailablePromoReq request);
    ValidatePromoResponse validatePromo(@Valid ValidatePromoRequest request);
    ApplyPromoResponse applyPromoCode(@Valid ApplyPromoRequest request);
    PaginatedResponse<UserServiceWiseRule> getUserPromos(String manualCode, Pageable pageable);
    PromoRedeemResponse redeemPromo(PromoRedeemRequest promoRedeemRequest);

    List<AppliedPointsPromoResponse> getAppliedPointsPromoResponse(List<CampaignWithPointsFilterDTO> campaignWithPointsFilterDTOS);
}
