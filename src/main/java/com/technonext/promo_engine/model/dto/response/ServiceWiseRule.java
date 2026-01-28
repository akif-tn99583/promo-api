package com.technonext.promo_engine.model.dto.response;

import com.technonext.promo_engine.model.entity.ServiceClass;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceWiseRule {
    private ServiceClass service;
    private List<AvailablePromoRule> availablePromoRules;
}
