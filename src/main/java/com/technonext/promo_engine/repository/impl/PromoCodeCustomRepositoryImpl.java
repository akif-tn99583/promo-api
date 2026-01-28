package com.technonext.promo_engine.repository.impl;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.technonext.promo_engine.model.entity.PromoCode;
import com.technonext.promo_engine.model.entity.QPromoCode;
import com.technonext.promo_engine.model.entity.QPromoUsage;
import com.technonext.promo_engine.repository.PromoCodeCustomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class PromoCodeCustomRepositoryImpl  implements PromoCodeCustomRepository {

    private final JPAQueryFactory queryFactory;

    @Override
    public List<PromoCode> getPromosUsedByUser(String userId) {
        QPromoUsage promoUsage = QPromoUsage.promoUsage;
        QPromoCode promoCode = QPromoCode.promoCode;


        return queryFactory.select(promoCode)
                .from(promoUsage)
                .join(promoCode).on(promoCode.id.eq(promoUsage.promoCode.id))
                .where(promoUsage.user.userId.eq(userId))
                .fetch();
    }
}
