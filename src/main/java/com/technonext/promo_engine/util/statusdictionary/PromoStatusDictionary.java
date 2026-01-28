package com.technonext.promo_engine.util.statusdictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PromoStatusDictionary {

    PROMO_DATA_FETCHED("113-004-0001-0", "Promo data fetched successfully"),
    PROMO_REDEEMED("113-004-0002-0", "Promo code redeemed successfully"),
    POINTS_PROMO_USAGE_HISTORY_FETCHED("113-004-0003-0", "Points promo usage history fetched successfully");

    private final String statusCode;
    private final String message;
}
