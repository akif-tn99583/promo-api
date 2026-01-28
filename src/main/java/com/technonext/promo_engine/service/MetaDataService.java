package com.technonext.promo_engine.service;

import com.technonext.promo_engine.model.enums.*;

import java.util.List;

public interface MetaDataService {
    List<DiscountType> getDiscountTypes();

    List<SegmentType> getSegmentTypes();

    List<PromoType> getPromoTypes();

    List<CampaignStatus> getCampaignStatuses();

    List<ServiceType> getServiceTypes();
}
