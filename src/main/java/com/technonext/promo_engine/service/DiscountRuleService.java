package com.technonext.promo_engine.service;

import com.technonext.promo_engine.model.dto.request.DiscountRuleRequest;
import com.technonext.promo_engine.model.dto.response.DiscountRuleResponse;

import java.util.List;

public interface DiscountRuleService {
    List<DiscountRuleResponse> getAllDiscountRules();
    DiscountRuleResponse getDiscountRuleById(String pId);
    DiscountRuleResponse createDiscountRule(DiscountRuleRequest request);
    DiscountRuleResponse updateDiscountRule(String pId, DiscountRuleRequest request);
    void deleteDiscountRule(String pId);
}
