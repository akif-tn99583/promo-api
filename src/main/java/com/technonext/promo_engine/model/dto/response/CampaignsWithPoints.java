package com.technonext.promo_engine.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CampaignsWithPoints {
    private AvailablePromoRule availablePromoRule;
    private List<ServiceTypeOptionDto> serviceTypeOptions;
    private Integer points;
}
