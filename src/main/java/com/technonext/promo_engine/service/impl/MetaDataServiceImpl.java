package com.technonext.promo_engine.service.impl;

import com.technonext.promo_engine.model.enums.*;
import com.technonext.promo_engine.service.MetaDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Log4j2
@RequiredArgsConstructor
public class MetaDataServiceImpl implements MetaDataService {

    @Override
    public List<DiscountType> getDiscountTypes() {
        return Arrays.stream(DiscountType.values())
                .collect(Collectors.toList());
    }

    @Override
    public List<SegmentType> getSegmentTypes() {
        return Arrays.stream(SegmentType.values())
                .collect(Collectors.toList());
    }


    @Override
    public List<PromoType> getPromoTypes() {
        return Arrays.stream(PromoType.values())
                .collect(Collectors.toList());
    }

    @Override
    public List<CampaignStatus> getCampaignStatuses() {
        return Arrays.stream(CampaignStatus.values())
                .collect(Collectors.toList());
    }

    @Override
    public List<ServiceType> getServiceTypes() {
        return Arrays.stream(ServiceType.values())
                .collect(Collectors.toList());
    }
}
