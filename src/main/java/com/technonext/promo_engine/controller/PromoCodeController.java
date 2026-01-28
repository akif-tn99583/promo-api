package com.technonext.promo_engine.controller;

import com.technonext.promo_engine.model.common.ApiResponse;
import com.technonext.promo_engine.model.dto.request.PromoCodeRequest;
import com.technonext.promo_engine.model.dto.response.PromoCodeResponse;
import com.technonext.promo_engine.model.entity.PromoCode;
import com.technonext.promo_engine.service.PromoCodeService;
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
@RequestMapping(AppRoutes.PromoAdminController.PROMO_CODES)
@RequiredArgsConstructor
public class PromoCodeController {

    private final PromoCodeService promoCodeService;

    @Operation(summary = "Get All Promo Codes", description = "Retrieve all active promo codes")
    @GetMapping
    public ResponseEntity<ApiResponse<List<PromoCodeResponse>>> getPromoCodes() {
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.PromoCode.PROMO_CODES_FETCHED,
                        promoCodeService.getAllPromoCodes()
                )
        );
    }

    @Operation(summary = "Get Promo Code", description = "Retrieve a specific promo code by promo code")
    @GetMapping("/code/{promoCode}")
    public ResponseEntity<ApiResponse<PromoCodeResponse>> getPromoByCode(@PathVariable String promoCode) {
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.PromoCode.PROMO_CODE_FETCHED,
                        promoCodeService.getPromoByCode(promoCode)
                )
        );
    }

    @Operation(summary = "Create Promo Code", description = "Create a new promo code")
    @PostMapping
    public ResponseEntity<ApiResponse<PromoCodeResponse>> createPromoCode(@Valid @RequestBody PromoCodeRequest request) {
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.PromoCode.PROMO_CODE_CREATED,
                        promoCodeService.createPromoCode(request)
                )
        );
    }

    @Operation(summary = "Generate Promo Codes", description = "Bulk generate promo codes")
    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<String>> generatePromoCodes() {
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.PromoCode.PROMO_CODES_GENERATED,
                        promoCodeService.generatePromoCodes()
                )
        );
    }

    @Operation(summary = "Update Promo Code", description = "Update an existing promo code")
    @PutMapping("/{pId}")
    public ResponseEntity<ApiResponse<PromoCodeResponse>> updatePromoCode(@PathVariable String pId,
                                                                          @Valid @RequestBody PromoCodeRequest request) {
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.PromoCode.PROMO_CODE_UPDATED,
                        promoCodeService.updatePromoCode(pId, request)
                )
        );
    }

    @Operation(summary = "Deactivate Promo Code", description = "Deactivate a promo code (soft delete)")
    @PatchMapping("/{pId}/deactivate")
    public ResponseEntity<ApiResponse<Void>> deactivatePromoCode(@PathVariable String pId) {
        promoCodeService.deactivatePromoCode(pId);
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.PromoCode.PROMO_CODE_DEACTIVATED,
                        null
                )
        );
    }

    @Operation(summary = "Used Promo Codes", description = "get all used promos by an user")
    @GetMapping("/{userId}/used-promos")
    public ResponseEntity<ApiResponse<List<PromoCode>>> getUserWiseUsedPromos(@PathVariable String userId) {

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.PromoCode.USED_PROMO_CODES,
                        promoCodeService.getUserWiseUsedPromos(userId)
                )
        );
    }

    @Operation(summary = "Get Promo Code by PID", description = "Retrieve a specific promo code by its PID")
    @GetMapping("/{pId}")
    public ResponseEntity<ApiResponse<PromoCodeResponse>> getPromoByPid(@PathVariable String pId) {
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.PromoCode.PROMO_CODE_FETCHED,
                        promoCodeService.getPromoByPID(pId)
                )
        );
    }
}