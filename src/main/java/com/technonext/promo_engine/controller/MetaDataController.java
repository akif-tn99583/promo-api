package com.technonext.promo_engine.controller;

import com.technonext.promo_engine.model.common.ApiResponse;
import com.technonext.promo_engine.model.enums.*;
import com.technonext.promo_engine.service.MetaDataService;
import com.technonext.promo_engine.util.ApiResponseUtil;
import com.technonext.promo_engine.util.AppRoutes;
import com.technonext.promo_engine.util.MessageConstants;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Log4j2
@RestController
@RequestMapping(AppRoutes.PromoAdminController.METADATA_URL)
@RequiredArgsConstructor
public class MetaDataController {

    private final MetaDataService metaDataService;

    @Operation(
            summary = "Get Discount Types",
            description = "Fetches all available discount types"
    )
    @GetMapping("/discount-types")
    public ResponseEntity<ApiResponse<List<DiscountType>>> getDiscountTypes() {

        List<DiscountType> discountTypes = metaDataService.getDiscountTypes();

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.MetaDataController.DISCOUNT_TYPES_FETCHED,
                        discountTypes
                )
        );
    }

    @Operation(
            summary = "Get Segment Types",
            description = "Fetches all available segment types"
    )
    @GetMapping("/segment-types")
    public ResponseEntity<ApiResponse<List<SegmentType>>> getSegmentTypes() {

        List<SegmentType> segmentTypes = metaDataService.getSegmentTypes();

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.MetaDataController.SEGMENT_TYPES_FETCHED,
                        segmentTypes
                )
        );
    }


    @Operation(
            summary = "Get Promo Types",
            description = "Fetches all available promo types"
    )
    @GetMapping("/promo-types")
    public ResponseEntity<ApiResponse<List<PromoType>>> getPromoTypes() {

        List<PromoType> promoTypes = metaDataService.getPromoTypes();

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.MetaDataController.PROMO_TYPES_FETCHED,
                        promoTypes
                )
        );
    }

    @Operation(
            summary = "Get Campaign Statuses",
            description = "Fetches all available campaign statuses"
    )
    @GetMapping("/campaign-statuses")
    public ResponseEntity<ApiResponse<List<CampaignStatus>>> getCampaignStatuses() {

        List<CampaignStatus> campaignStatuses = metaDataService.getCampaignStatuses();

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.MetaDataController.CAMPAIGN_STATUSES_FETCHED,
                        campaignStatuses
                )
        );
    }

    @Operation(
            summary = "Get Service Types",
            description = "Fetches all available service types"
    )
    @GetMapping("/service-types")
    public ResponseEntity<ApiResponse<List<ServiceType>>> getServiceTypes() {

        List<ServiceType> serviceTypes = metaDataService.getServiceTypes();

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.MetaDataController.SERVICE_TYPES_FETCHED,
                        serviceTypes
                )
        );
    }

}
