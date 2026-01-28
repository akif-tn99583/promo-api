// PromoCampaignCustomRepositoryImpl.java
package com.technonext.promo_engine.repository.impl;

import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.technonext.promo_engine.model.dto.response.CampaignEligibilityDto;
import com.technonext.promo_engine.model.entity.*;
import com.technonext.promo_engine.model.enums.CampaignStatus;
import com.technonext.promo_engine.repository.PromoCampaignCustomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Log4j2
@Repository
@RequiredArgsConstructor
public class PromoCampaignCustomRepositoryImpl implements PromoCampaignCustomRepository {

    private final JPAQueryFactory queryFactory;

    @Override
    public List<CampaignEligibilityDto> findEligibleCampaignsQueryDsl(List<Long> serviceClassIds) {
        log.debug("Finding eligible campaigns for service class IDs: {}", serviceClassIds);

        QPromoCampaign campaign = QPromoCampaign.promoCampaign;
        QDiscountRule discountRule = QDiscountRule.discountRule;
        QServiceClass serviceClass = QServiceClass.serviceClass;
        QPromoCode promoCode = QPromoCode.promoCode;

        LocalDateTime now = LocalDateTime.now();

        List<CampaignEligibilityDto> results = queryFactory
                .select(Projections.constructor(CampaignEligibilityDto.class,
                        campaign.id,                           // campaignId
                        campaign.name,                         // campaignName
                        campaign.promoType,                    // promoType
                        campaign.endDate,                      // expiryDate
                        campaign.startDate,                    // startDate
                        campaign.imageUrl,                     // bannerImageUrl
                        campaign.shortText,                    // shortText
                        discountRule.name,                     // discountRuleName
                        discountRule.discountType,             // discountType
                        discountRule.discountValue,            // discountValue
                        discountRule.maxDiscountCap,           // maxDiscountCap
                        discountRule.minFareThreshold,         // minFareThreshold
                        discountRule.requiresPromo,            // requiresPromoCode
                        serviceClass.id,                       // serviceClassId
                        serviceClass.serviceType,              // serviceType
                        serviceClass.serviceOption,            // serviceOption
                        serviceClass.scheduleType,             // scheduleType (added)
                        serviceClass.tripType,                 // tripType (added)
                        serviceClass.bookingType,              // bookingType (added)
                        serviceClass.serviceCategory,          // serviceCategory (added)
                        promoCode.code                         // promoCode (can be null)
                ))
                .from(campaign)
                .innerJoin(campaign.discountRule, discountRule)
                .innerJoin(campaign.allowedServices, serviceClass)
                .leftJoin(campaign.promoCodes, promoCode)
                .on(promoCode.isActive.isTrue()
                        .and(promoCode.currentUses.lt(promoCode.maxUse)))
                .where(buildBasicFilters(serviceClassIds, now))
                .orderBy(campaign.priority.asc(), serviceClass.id.asc())
                .fetch();

        log.debug("Found {} eligible campaign entries", results.size());
        return results;
    }

    private BooleanExpression buildBasicFilters(List<Long> serviceClassIds, LocalDateTime now) {
        QPromoCampaign campaign = QPromoCampaign.promoCampaign;
        QServiceClass serviceClass = QServiceClass.serviceClass;

        return campaign.status.eq(CampaignStatus.ACTIVE)
                .and(campaign.startDate.loe(now))
                .and(campaign.endDate.goe(now))
                .and(serviceClass.id.in(serviceClassIds))
                // Additional business rule filters
                .and(campaign.maxTotalUses.isNull()
                        .or(campaign.currentTotalUses.lt(campaign.maxTotalUses)))
                .and(campaign.budgetLimit.isNull()
                        .or(campaign.currentSpend.lt(campaign.budgetLimit)));
    }

    @Override
    public PromoCampaign findPromoCampaignByCodeDsl(String promoCode, String userId, String campaignPid) {
        QPromoCampaign campaign = QPromoCampaign.promoCampaign;
        QPromoCode qPromoCode = QPromoCode.promoCode;

        return queryFactory
                .selectFrom(campaign)
                .join(campaign.promoCodes, qPromoCode)
                .where(
                        qPromoCode.code.eq(promoCode)
                                .and(qPromoCode.isActive.isTrue())
                                .and(qPromoCode.userSpecific.userId.isNull().or(qPromoCode.userSpecific.userId.eq(userId)))
                                .and(campaign.pid.eq(campaignPid))
                                .and(campaign.status.eq(CampaignStatus.ACTIVE))
                )
                .fetchOne();
    }
}
