package com.technonext.promo_engine.model.dto.response;

import com.technonext.promo_engine.model.enums.SegmentType;
import lombok.Data;

import java.time.Instant;
import java.util.Map;

@Data
public class UserSegmentResponse {
    private Long id;
    private String pid;
    private String name;
    private String description;
    private SegmentType segmentType;
    private Map<String, Object> criteria;
    private Boolean isActive;
    private Instant createdAt;
    private String createdBy;
}
