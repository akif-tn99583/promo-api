package com.technonext.promo_engine.repository;

import com.technonext.promo_engine.model.entity.PromoCode;

import java.util.List;

public interface PromoCodeCustomRepository {
    List<PromoCode> getPromosUsedByUser(String userId);
}
