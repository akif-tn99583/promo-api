package com.technonext.promo_engine.controller;

import com.technonext.promo_engine.model.common.ApiResponse;
import com.technonext.promo_engine.model.dto.response.CampaignServiceClassResponse;
import com.technonext.promo_engine.service.CampaignServiceClassService;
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
@RequestMapping(AppRoutes.PromoAdminController.SERVICE_CLASSES)
@RequiredArgsConstructor
public class CampaignServiceClassController {

    private final CampaignServiceClassService campaignServiceClassService;

    @Operation(
            summary = "Fetch Service Classes",
            description = "Fetches all service classes for campaign"
    )
    @GetMapping()
    public ResponseEntity<ApiResponse<List<CampaignServiceClassResponse>>> getServiceClasses() {

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.CampaignServiceClassController.SERVICE_CLASSES_FETCHED,
                        campaignServiceClassService.getAllServiceClasses()
                )
        );
    }

}
