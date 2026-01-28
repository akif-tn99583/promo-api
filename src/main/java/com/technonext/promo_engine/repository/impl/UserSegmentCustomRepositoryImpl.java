package com.technonext.promo_engine.repository.impl;

import com.querydsl.core.QueryResults;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.technonext.promo_engine.model.entity.*;
import com.technonext.promo_engine.repository.UserSegmentCustomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class UserSegmentCustomRepositoryImpl implements UserSegmentCustomRepository {

    private final JPAQueryFactory queryFactory;

    @Override
    public List<UserSegment> findUserSegmentsByUserId(String userId) {
        QUserSegment userSegment = QUserSegment.userSegment;
        QUserSegmentMembership usm = QUserSegmentMembership.userSegmentMembership;

        return queryFactory.selectFrom(userSegment)
                .join(usm).on(userSegment.id.eq(usm.segment.id))
                .where(usm.user.userId.eq(userId))
                .fetch();
    }

    @Override
    public Page<Users> findUserDetailsBySegment(String segmentPid, Pageable pageable) {
        QUserSegmentMembership usm = QUserSegmentMembership.userSegmentMembership;
        QUsers users = QUsers.users;

        QueryResults<Users> results = queryFactory.selectFrom(users)
                .join(usm).on(users.userId.eq(usm.user.userId))
                .where(usm.segment.pid.eq(segmentPid)
                        .and(usm.segment.isActive.eq(true)))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetchResults();

        return new PageImpl<>(results.getResults(), pageable, results.getTotal());
    }
}
