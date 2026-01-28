package com.technonext.promo_engine.repository;

import java.util.List;

public interface ServiceClassCustomRepository {
    List<Long> findIdsByServiceKeysQueryDsl(List<String> serviceKeys);
}