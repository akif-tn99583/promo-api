package com.technonext.promo_engine.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GetAvailablePromoRes {
    private String promoSearchId;
    private String userId;
    private boolean hasAvailablePromos;
    private List<ServiceWiseRule> serviceWiseRules;
    private String message;
}
