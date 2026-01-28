package com.technonext.promo_engine.util;


import com.technonext.promo_engine.model.common.ApiResponse;
import com.technonext.promo_engine.model.common.MetaData;
import com.technonext.promo_engine.model.enums.common.InternalResponseStatus;

import java.time.Instant;

public class ApiResponseUtil {

    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .status(InternalResponseStatus.SUCCESS.name())
                .message(message)
                .data(data)
                .meta(buildMeta())
                .build();
    }

    public static <T> ApiResponse<T> failure(String message, T data) {
        return ApiResponse.<T>builder()
                .status(InternalResponseStatus.FAILED.name())
                .message(message)
                .data(data)
                .meta(buildMeta())
                .build();
    }

    private static MetaData buildMeta() {
        return MetaData.builder()
                .timestamp(Instant.now().toString())
                .build();
    }
}
