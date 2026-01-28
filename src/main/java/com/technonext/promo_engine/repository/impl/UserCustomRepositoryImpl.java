package com.technonext.promo_engine.repository.impl;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.QueryResults;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.technonext.promo_engine.model.dto.request.SearchUserRequest;
import com.technonext.promo_engine.model.entity.QUsers;
import com.technonext.promo_engine.model.entity.Users;
import com.technonext.promo_engine.repository.UserCustomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class UserCustomRepositoryImpl implements UserCustomRepository {

    private final JPAQueryFactory queryFactory;

    @Override
    public Page<Users> searchUsers(SearchUserRequest request, Pageable pageable) {
        QUsers users = QUsers.users;
        BooleanBuilder predicate = new BooleanBuilder();

        if (request.getPhone() != null) {
            predicate.and(users.phone.containsIgnoreCase(request.getPhone()));
        }

        if (request.getIsCorporate() != null) {
            predicate.and(users.isCorporate.eq(request.getIsCorporate()));
        }

        if (request.getLifetimeTrips() != null) {
            predicate.and(users.lifetimeTrips.eq(request.getLifetimeTrips()));
        }

        QueryResults<Users> results = queryFactory.selectFrom(users)
                .where(predicate)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetchResults();

        return new PageImpl<>(results.getResults(), pageable, results.getTotal());
    }
}
