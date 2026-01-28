package com.technonext.promo_engine.repository.impl;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.technonext.promo_engine.model.entity.QUserBlacklist;
import com.technonext.promo_engine.repository.UserBlacklistCustomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class UserBlacklistCustomRepositoryImpl implements UserBlacklistCustomRepository {

    private final JPAQueryFactory queryFactory;

    @Override
    public boolean checkIfUserIsBlacklisted(String userId, String campaignPid) {

        QUserBlacklist userBlacklist = QUserBlacklist.userBlacklist;

        BooleanExpression campaignCondition = userBlacklist.campaign.isNull();
        if (campaignPid != null) {
            campaignCondition = campaignCondition.or(userBlacklist.campaign.pid.eq(campaignPid));
        }

        Long count = queryFactory.select(userBlacklist.count())
                .from(userBlacklist)
                .where(userBlacklist.user.userId.eq(userId)
                        .and(campaignCondition))
                .fetchOne();

        return count != null && count > 0;
    }
}
