package com.technonext.promo_engine.model.dto.response;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CampaignServiceClassResponse {
    private Long id;
    private String normalizedName;
}
