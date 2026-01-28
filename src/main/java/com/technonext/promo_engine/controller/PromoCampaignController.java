package com.technonext.promo_engine.controller;

import com.technonext.promo_engine.model.common.ApiResponse;
import com.technonext.promo_engine.model.common.PaginatedResponse;
import com.technonext.promo_engine.model.dto.request.CampaignWithPointsFilterDTO;
import com.technonext.promo_engine.model.dto.request.PromoCampaignRequest;
import com.technonext.promo_engine.model.dto.response.CampaignsWithPoints;
import com.technonext.promo_engine.model.dto.response.PromoCampaignResponse;
import com.technonext.promo_engine.model.dto.response.UserServiceWiseRule;
import com.technonext.promo_engine.service.PromoCampaignService;
import com.technonext.promo_engine.util.ApiResponseUtil;
import com.technonext.promo_engine.util.AppRoutes;
import com.technonext.promo_engine.util.MessageConstants;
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
@RequestMapping(AppRoutes.PromoAdminController.PROMO_CAMPAIGNS)
@RequiredArgsConstructor
public class PromoCampaignController {

    private final PromoCampaignService promoCampaignService;

    @Operation(summary = "Create a New Promo Campaign", description = "Create a new promotional campaign with the provided details")
    @PostMapping(AppRoutes.PromoAdminController.CREATE_OR_UPDATE_CAMPAIGN)
    public ResponseEntity<ApiResponse<PromoCampaignResponse>> createCampaign(
            @RequestBody @Valid PromoCampaignRequest promoCampaignRequest) {

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.PromoCampaignController.CAMPAIGN_CREATED,
                        promoCampaignService.createOrUpdateCampaign(promoCampaignRequest)
                    )
            );
    }

    @Operation(summary = "Get a campaign by ID", description = "Get a campaign by its ID")
    @GetMapping(AppRoutes.PromoAdminController.GET_CAMPAIGN_BY_PID)
    public ResponseEntity<ApiResponse<PromoCampaignResponse>> getCampaignByPid(
            @PathVariable String pId) {

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.PromoCampaignController.CAMPAIGN_FETCHED,
                        promoCampaignService.getCampaignByPid(pId)
                )
        );
    }

    @Operation(summary = "Get all campaigns", description = "Get all promotional campaigns with pagination")
    @GetMapping
    public ResponseEntity<ApiResponse<PaginatedResponse<PromoCampaignResponse>>> getAllCampaigns(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.PromoCampaignController.CAMPAIGN_LIST_FETCHED,
                        promoCampaignService.getAllCampaigns(pageable)
                )
        );
    }

    @Operation(summary = "Get all campaigns with points", description = "Get all promotional campaigns with points with pagination")
    @GetMapping(AppRoutes.PromoAdminController.PROMO_CAMPAIGNS_WITH_POINTS)
    public ResponseEntity<ApiResponse<PaginatedResponse<CampaignsWithPoints>>> getAllCampaignsWithPoints(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.PromoCampaignController.CAMPAIGN_LIST_FETCHED_WITH_POINTS,
                        promoCampaignService.getAllCampaignsWithPoints(pageable)
                )
        );
    }

    @PostMapping(AppRoutes.PromoAdminController.PROMO_CAMPAIGNS_WITH_POINTS)
    public ResponseEntity<ApiResponse<List<CampaignsWithPoints>>> getAllCampaignsWithPoints(
           @Valid @RequestBody(required = false) List<CampaignWithPointsFilterDTO> filters
    ) {

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.PromoCampaignController.CAMPAIGN_LIST_FETCHED_WITH_POINTS,
                        promoCampaignService.getAllFilteredCampaignsWithPoints(filters)
                )
        );
    }
}
