package com.technonext.promo_engine.model.dto.request;

import com.technonext.promo_engine.model.entity.ServiceClass;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplyPromoRequest {
    
    @NotBlank
    private String code;
    
    private String tripRequestId;
    @NotNull
    private String tripId;
    
    // Financial details
    @NotNull
    private BigDecimal originalFare;
    
    // Trip context
    private String paymentMethod;
    private ServiceClass serviceClass;
    @NotNull
    private String campaignPid;

    @NotNull
    private String userId;
}