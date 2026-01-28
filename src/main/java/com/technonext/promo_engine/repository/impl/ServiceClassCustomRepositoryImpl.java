package com.technonext.promo_engine.repository.impl;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.technonext.promo_engine.model.entity.QServiceClass;
import com.technonext.promo_engine.repository.ServiceClassCustomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class ServiceClassCustomRepositoryImpl implements ServiceClassCustomRepository {

    private final JPAQueryFactory queryFactory;

    @Override
    public List<Long> findIdsByServiceKeysQueryDsl(List<String> serviceKeys) {
        QServiceClass serviceClass = QServiceClass.serviceClass;

        return queryFactory
                .select(serviceClass.id)
                .from(serviceClass)
                .where(serviceClass.serviceType.stringValue()
                        .concat("_")
                        .concat(serviceClass.serviceOption.stringValue())
                        .in(serviceKeys))
                .fetch();
    }
}