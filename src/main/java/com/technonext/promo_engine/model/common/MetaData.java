package com.technonext.promo_engine.model.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MetaData {
    private String timestamp;
    private String traceId;
    private String apiVersion;
    private String requestId;
    private String environment;
    private String region;
    private String clientIp;
    private Long requestTime;
    private String correlationId;
    private RateLimitInfo rateLimit;
}
