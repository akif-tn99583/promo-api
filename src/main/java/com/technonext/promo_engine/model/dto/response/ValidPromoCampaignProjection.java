package com.technonext.promo_engine.model.dto.response;

import java.time.LocalDate;

public interface ValidPromoCampaignProjection {
    Long getPromoCodeId();
    String getPromoCode();
    Boolean getPromoCodeActive();

    Long getCampaignId();
    String getCampaignName();
    String getCampaignStatus();
    LocalDate getCampaignStartDate();
    LocalDate getCampaignEndDate();
    Integer getMinUserAgeDays();
    Integer getMaxUserLifetimeTrips();
    Integer getMaxUsesPerUser();
    Integer getMaxUsesPerDay();
}
