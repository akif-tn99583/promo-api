package com.technonext.promo_engine.model.dto.response;

import com.technonext.promo_engine.model.enums.CodeType;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDateTime;

@Data
public class PromoCodeResponse {
    private Long id;
    private String pid;
    private String code;
    private Boolean isActive;
    private Boolean isSingleUse;
    private Boolean isUserSpecific;
    private Long userSpecificId;
    private CodeType codeType;
    private Integer maxUse;
    private Integer currentUses;
    private LocalDateTime firstUsedAt;
    private LocalDateTime lastUsedAt;
    private Instant createdAt;
    private String createdBy;
}
