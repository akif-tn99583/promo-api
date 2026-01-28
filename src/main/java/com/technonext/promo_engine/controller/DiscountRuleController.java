package com.technonext.promo_engine.controller;

import com.technonext.promo_engine.model.common.ApiResponse;
import com.technonext.promo_engine.model.dto.request.DiscountRuleRequest;
import com.technonext.promo_engine.model.dto.response.DiscountRuleResponse;
import com.technonext.promo_engine.service.DiscountRuleService;

import com.technonext.promo_engine.util.ApiResponseUtil;
import com.technonext.promo_engine.util.AppRoutes;
import com.technonext.promo_engine.util.MessageConstants;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Log4j2
@RestController
@RequestMapping(AppRoutes.PromoAdminController.DISCOUNT_RULES)
@RequiredArgsConstructor
public class DiscountRuleController {

    private final DiscountRuleService discountRuleService;

    @Operation(summary = "Get All Discount Rules", description = "Retrieve all active discount rules")
    @GetMapping
    public ResponseEntity<ApiResponse<List<DiscountRuleResponse>>> getDiscountRules() {
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.DiscountRule.DISCOUNT_RULES_FETCHED,
                        discountRuleService.getAllDiscountRules()
                )
        );
    }

    @Operation(summary = "Get Discount Rule", description = "Retrieve a specific discount rule by PID")
    @GetMapping("/{pId}")
    public ResponseEntity<ApiResponse<DiscountRuleResponse>> getDiscountRuleById(@PathVariable String pId) {
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.DiscountRule.DISCOUNT_RULE_FETCHED,
                        discountRuleService.getDiscountRuleById(pId)
                )
        );
    }

    @Operation(summary = "Create Discount Rule", description = "Create a new discount rule")
    @PostMapping
    public ResponseEntity<ApiResponse<DiscountRuleResponse>> createDiscountRule(@Valid @RequestBody DiscountRuleRequest request) {
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.DiscountRule.DISCOUNT_RULE_CREATED,
                        discountRuleService.createDiscountRule(request)
                )
        );
    }

    @Operation(summary = "Update Discount Rule", description = "Update an existing discount rule")
    @PutMapping("/{pId}")
    public ResponseEntity<ApiResponse<DiscountRuleResponse>> updateDiscountRule(@PathVariable String pId,
                                                                                @Valid @RequestBody DiscountRuleRequest request) {
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.DiscountRule.DISCOUNT_RULE_UPDATED,
                        discountRuleService.updateDiscountRule(pId, request)
                )
        );
    }

    @Operation(summary = "Delete Discount Rule", description = "Delete a discount rule (soft delete)")
    @DeleteMapping("/{pId}")
    public ResponseEntity<ApiResponse<Void>> deleteDiscountRule(@PathVariable String pId) {
        discountRuleService.deleteDiscountRule(pId);
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.DiscountRule.DISCOUNT_RULE_DELETED,
                        null
                )
        );
    }
}