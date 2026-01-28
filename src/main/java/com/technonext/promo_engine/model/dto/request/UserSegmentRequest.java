package com.technonext.promo_engine.model.dto.request;

import com.technonext.promo_engine.model.enums.SegmentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

@Data
public class UserSegmentRequest {
    @NotBlank
    private String name;

    private String description;

    @NotNull
    private SegmentType segmentType;

    @NotNull
    private Map<String, Object> criteria;

    private Boolean isActive = true;
}
