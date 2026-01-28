package com.technonext.promo_engine.service;

import com.technonext.promo_engine.model.dto.request.PromoCodeRequest;
import com.technonext.promo_engine.model.dto.response.PromoCodeResponse;
import com.technonext.promo_engine.model.entity.PromoCode;

import java.util.List;

public interface PromoCodeService {
    List<PromoCodeResponse> getAllPromoCodes();
    PromoCodeResponse getPromoByCode(String code);
    PromoCodeResponse createPromoCode(PromoCodeRequest request);
    //List<PromoCodeResponse> generatePromoCodes(GeneratePromoCodesRequest request);

    PromoCodeResponse updatePromoCode(String pId, PromoCodeRequest request);

    void deactivatePromoCode(String pId);
    List<PromoCode> getUserWiseUsedPromos(String userId);
    String generatePromoCodes();
    PromoCodeResponse getPromoByPID(String pid);
}
