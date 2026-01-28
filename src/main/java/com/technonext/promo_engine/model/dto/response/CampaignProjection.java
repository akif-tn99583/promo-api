package com.technonext.promo_engine.model.dto.response;

import com.technonext.promo_engine.model.enums.DiscountType;
import com.technonext.promo_engine.model.enums.PromoType;
import com.technonext.promo_engine.model.enums.ServiceType;
import com.technonext.promo_engine.model.enums.ServiceOption;
import com.technonext.promo_engine.model.enums.ScheduleType;
import com.technonext.promo_engine.model.enums.TripType;
import com.technonext.promo_engine.model.enums.BookingType;
import com.technonext.promo_engine.model.enums.ServiceCategory;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface CampaignProjection {
    String getCampaignId();
    String getCampaignName();
    String getDescription();
    String[] getConditions();
    PromoType getPromoType();
    LocalDateTime getExpiryDate();
    String getImageUrl();
    String getShortText();
    Integer getRequiredPoints();
    String getDiscountRuleName();
    DiscountType getDiscountType();
    BigDecimal getDiscountValue();
    BigDecimal getMaxDiscountCap();
    BigDecimal getMinFareThreshold();
    Boolean getRequiresPromoCode();
    Long getServiceClassId();
    String getNormalizedName(); // Added for clarity
    ServiceType getServiceType();
    ServiceOption getServiceOption();
    ScheduleType getScheduleType();
    TripType getTripType();
    BookingType getBookingType();
    ServiceCategory getServiceCategory();
    String getPromoCode();
}
