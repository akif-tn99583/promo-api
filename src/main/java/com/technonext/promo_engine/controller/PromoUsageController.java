package com.technonext.promo_engine.controller;

import com.technonext.promo_engine.model.common.ApiResponse;
import com.technonext.promo_engine.model.common.MetaData;
import com.technonext.promo_engine.model.common.PaginatedResponse;
import com.technonext.promo_engine.model.dto.request.*;
import com.technonext.promo_engine.model.dto.response.*;
import com.technonext.promo_engine.service.PromoUsageService;
import com.technonext.promo_engine.util.ApiResponseUtil;
import com.technonext.promo_engine.util.AppRoutes;
import com.technonext.promo_engine.util.DateTimeUtils;
import com.technonext.promo_engine.util.MessageConstants;
import com.technonext.promo_engine.util.statusdictionary.PromoStatusDictionary;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Log4j2
@RestController
@RequestMapping(AppRoutes.PromoUsageController.ROOT_URL)
@RequiredArgsConstructor
public class PromoUsageController {

    private final PromoUsageService promoUsageService;

    @Operation(summary = "Gets all promo available based on the given params in a service_option wise array")
    @PostMapping(AppRoutes.PromoUsageController.GET_AVAILABLE_PROMOS)
    public ResponseEntity<ApiResponse<GetAvailablePromoRes>> getAvailablePromos(
            @Valid @RequestBody GetAvailablePromoReq request) {

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.PromoUsageController.PROMO_DATA_FETCHED,
                        promoUsageService.getServiceWiseAvailablePromo(request)
                )
        );
    }

    @Operation(summary = "Validates Promo")
    @PostMapping(AppRoutes.PromoUsageController.VALIDATE_PROMO_CODE)
    public ResponseEntity<ApiResponse<ValidatePromoResponse>> validatePromo(
            @Valid @RequestBody ValidatePromoRequest request) {

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.PromoUsageController.PROMO_DATA_FETCHED,
                        promoUsageService.validatePromo(request)
                )
        );
    }

    @Operation(summary = "Apply Promo Code")
    @PostMapping(AppRoutes.PromoUsageController.APPLY_PROMO)
    public ResponseEntity<ApiResponse<ApplyPromoResponse>> applyPromo(
            @Valid @RequestBody ApplyPromoRequest request) {

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.PromoUsageController.PROMO_CODE_APPLIED,
                        promoUsageService.applyPromoCode(request)
                )
        );
    }

    // Add to PromoUsageController

    @Operation(summary = "Gets user's personal promo codes")
    @GetMapping(AppRoutes.PromoUsageController.GET_MY_PROMOS)
    public ResponseEntity<ApiResponse<PaginatedResponse<UserServiceWiseRule>>> getMyPromos(
            @RequestParam(value = "manual_code",required = false) String manualCode,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {

        Pageable pageable = PageRequest.of(page, size);

        PaginatedResponse<UserServiceWiseRule> userPromos = promoUsageService.getUserPromos(manualCode, pageable);

        return ResponseEntity.ok(
                ApiResponse.<PaginatedResponse<UserServiceWiseRule>>builder()
                        .status(PromoStatusDictionary.PROMO_DATA_FETCHED.getStatusCode())
                        .message(PromoStatusDictionary.PROMO_DATA_FETCHED.getMessage())
                        .data(userPromos)
                        .meta(MetaData.builder()
                                .timestamp(DateTimeUtils.getIsoTimestamp())
                                .build())
                        .build()
        );
    }

    @Operation(summary = "Redeem promo code with points")
    @PostMapping(AppRoutes.PromoUsageController.REDEEM_PROMO)
    public ResponseEntity<ApiResponse<PromoRedeemResponse>> redeemPromo(
            @Valid @RequestBody PromoRedeemRequest request
    ) {

        return ResponseEntity.ok(
                ApiResponse.<PromoRedeemResponse>builder()
                        .status(PromoStatusDictionary.PROMO_REDEEMED.getStatusCode())
                        .message(PromoStatusDictionary.PROMO_REDEEMED.getMessage())
                        .data(promoUsageService.redeemPromo(request))
                        .meta(MetaData.builder()
                                .timestamp(DateTimeUtils.getIsoTimestamp())
                                .build())
                        .build()
        );
    }

    @Operation(summary = "Gets points promo usage history by user")
    @PostMapping(AppRoutes.PromoUsageController.GET_POINTS_PROMO_USAGE_HISTORY)
    public ResponseEntity<ApiResponse<List<AppliedPointsPromoResponse>>> getPointsPromoUsageHistory(
            @Valid @RequestBody List<CampaignWithPointsFilterDTO> campaignWithPointsFilterDTO
    ) {

        return ResponseEntity.ok(
                ApiResponse.<List<AppliedPointsPromoResponse>>builder()
                        .status(PromoStatusDictionary.POINTS_PROMO_USAGE_HISTORY_FETCHED.getStatusCode())
                        .message(PromoStatusDictionary.POINTS_PROMO_USAGE_HISTORY_FETCHED.getMessage())
                        .data(promoUsageService.getAppliedPointsPromoResponse(campaignWithPointsFilterDTO))
                        .meta(MetaData.builder()
                                .timestamp(DateTimeUtils.getIsoTimestamp())
                                .build())
                        .build()
        );
    }
}
