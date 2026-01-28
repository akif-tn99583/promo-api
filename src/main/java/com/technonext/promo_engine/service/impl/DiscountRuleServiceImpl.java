package com.technonext.promo_engine.service.impl;

import com.technonext.promo_engine.model.dto.request.DiscountRuleRequest;
import com.technonext.promo_engine.model.dto.response.DiscountRuleResponse;
import com.technonext.promo_engine.model.entity.DiscountRule;
import com.technonext.promo_engine.repository.DiscountRuleRepository;
import com.technonext.promo_engine.service.DiscountRuleService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Log4j2
@RequiredArgsConstructor
public class DiscountRuleServiceImpl implements DiscountRuleService {

    private final DiscountRuleRepository repository;

    @Override
    public List<DiscountRuleResponse> getAllDiscountRules() {
        return repository.findByIsActiveTrueOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public DiscountRuleResponse getDiscountRuleById(String pId) {
        DiscountRule rule = repository.findByPidAndIsActiveTrue(pId)
                .orElseThrow(() -> new EntityNotFoundException("Discount rule not found"));
        return toResponse(rule);
    }

    @Override
    public DiscountRuleResponse createDiscountRule(DiscountRuleRequest request) {
        DiscountRule rule = toEntity(request);
        rule = repository.save(rule);
        return toResponse(rule);
    }

    @Override
    public DiscountRuleResponse updateDiscountRule(String pId, DiscountRuleRequest request) {
        DiscountRule rule = repository.findByPidAndIsActiveTrue(pId)
                .orElseThrow(() -> new EntityNotFoundException("Discount rule not found"));

        updateEntity(rule, request);
        rule = repository.save(rule);
        return toResponse(rule);
    }

    @Override
    public void deleteDiscountRule(String pId) {
        DiscountRule rule = repository.findByPidAndIsActiveTrue(pId)
                .orElseThrow(() -> new EntityNotFoundException("Discount rule not found"));

        rule.setIsActive(false);
        repository.save(rule);
    }

    // Helper methods
    private DiscountRule toEntity(DiscountRuleRequest request) {
        DiscountRule rule = new DiscountRule();
        rule.setName(request.getName());
        rule.setDiscountType(request.getDiscountType());
        rule.setDiscountValue(request.getDiscountValue());
        rule.setMaxDiscountCap(request.getMaxDiscountCap());
        rule.setMinFareThreshold(request.getMinFareThreshold());
        rule.setRequiresPromo(request.getRequiresPromo());
        rule.setIsActive(true);
        return rule;
    }

    private void updateEntity(DiscountRule rule, DiscountRuleRequest request) {
        rule.setName(request.getName());
        rule.setDiscountType(request.getDiscountType());
        rule.setDiscountValue(request.getDiscountValue());
        rule.setMaxDiscountCap(request.getMaxDiscountCap());
        rule.setMinFareThreshold(request.getMinFareThreshold());
        rule.setRequiresPromo(request.getRequiresPromo());
    }

    private DiscountRuleResponse toResponse(DiscountRule rule) {
        DiscountRuleResponse response = new DiscountRuleResponse();
        response.setId(rule.getId());
        response.setPid(rule.getPid());
        response.setName(rule.getName());
        response.setDiscountType(rule.getDiscountType());
        response.setDiscountValue(rule.getDiscountValue());
        response.setMaxDiscountCap(rule.getMaxDiscountCap());
        response.setMinFareThreshold(rule.getMinFareThreshold());
        response.setRequiresPromo(rule.getRequiresPromo());
        response.setIsActive(rule.getIsActive());
        response.setCreatedAt(rule.getCreatedAt());
        response.setCreatedBy(rule.getCreatedBy());
        return response;
    }
}
