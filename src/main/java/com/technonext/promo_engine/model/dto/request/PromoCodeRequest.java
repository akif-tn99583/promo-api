package com.technonext.promo_engine.model.dto.request;

import com.technonext.promo_engine.model.enums.CodeType;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PromoCodeRequest {
    @NotBlank
    private String code;

    private Boolean isSingleUse = false;
    private Boolean isUserSpecific = false;
    private String userSpecificId;
    private CodeType codeType = CodeType.MANUAL;
    private Integer maxUse = 0;
}