package com.technonext.promo_engine.service.impl;

import com.technonext.promo_engine.model.dto.response.CampaignServiceClassResponse;
import com.technonext.promo_engine.repository.ServiceClassRepository;
import com.technonext.promo_engine.service.CampaignServiceClassService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CampaignServiceClassServiceImpl implements CampaignServiceClassService {

    private final ServiceClassRepository serviceClassRepository;

    @Override
    public List<CampaignServiceClassResponse> getAllServiceClasses() {
        return serviceClassRepository.findAllServiceClasses()
                .stream()
                .map(p -> new CampaignServiceClassResponse(p.getId(), p.getNormalizedName()))
                .toList();
    }
}
