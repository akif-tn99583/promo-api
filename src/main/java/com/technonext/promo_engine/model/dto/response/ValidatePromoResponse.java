package com.technonext.promo_engine.model.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ValidatePromoResponse {
    private Boolean isValid;
}
