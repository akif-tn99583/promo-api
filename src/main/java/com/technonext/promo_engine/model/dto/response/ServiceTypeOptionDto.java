package com.technonext.promo_engine.model.dto.response;

import com.technonext.promo_engine.model.enums.ServiceOption;
import com.technonext.promo_engine.model.enums.ServiceType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceTypeOptionDto {
    private ServiceType serviceType;
    private ServiceOption serviceOption;
}
