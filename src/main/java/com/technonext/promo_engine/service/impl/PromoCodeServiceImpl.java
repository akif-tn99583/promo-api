package com.technonext.promo_engine.service.impl;

import com.technonext.promo_engine.model.dto.request.PromoCodeRequest;
import com.technonext.promo_engine.model.dto.response.PromoCodeResponse;
import com.technonext.promo_engine.model.entity.PromoCode;
import com.technonext.promo_engine.model.entity.Users;
import com.technonext.promo_engine.repository.PromoCodeRepository;
import com.technonext.promo_engine.repository.UserRepository;
import com.technonext.promo_engine.service.PromoCodeService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PromoCodeServiceImpl implements PromoCodeService {

    private final PromoCodeRepository repository;
    private final UserRepository userRepository;

    @Override
    public List<PromoCodeResponse> getAllPromoCodes() {
        return repository.findByIsActiveTrueOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public PromoCodeResponse getPromoByCode(String code) {
        PromoCode promoCode = repository.findByCode(code)
                .orElseThrow(() -> new EntityNotFoundException("Promo code not found"));
        return toResponse(promoCode);
    }

    @Override
    public PromoCodeResponse createPromoCode(PromoCodeRequest request) {

        Optional<PromoCode> promoCodeOptional = repository.findByCode(request.getCode());

        if (promoCodeOptional.isPresent()) {
            PromoCode promoCode = promoCodeOptional.get();
            if (!promoCode.getIsActive()) {
                promoCode.setIsActive(true);
                promoCode.setUpdatedAt(Instant.now());
                return toResponse(repository.save(promoCode));
            } else {
                throw new IllegalArgumentException("Promo code already exists");
            }
        }

        PromoCode promoCode = toEntity(request);
        promoCode = repository.save(promoCode);
        return toResponse(promoCode);
    }

//    @Override
//    public List<PromoCodeResponse> generatePromoCodes(GeneratePromoCodesRequest request) {
//        List<PromoCode> promoCodes = new ArrayList<>();
//
//        for (int i = 0; i < request.getQuantity(); i++) {
//            String code = generateUniqueCode(request.getPrefix());
//
//            PromoCode promoCode = new PromoCode();
//            promoCode.setCode(code);
//            promoCode.setIsSingleUse(request.getIsSingleUse());
//            promoCode.setCodeType(request.getCodeType());
//            promoCode.setMaxUse(request.getMaxUse());
//            promoCode.setIsActive(true);
//
//            promoCodes.add(promoCode);
//        }
//
//        List<PromoCode> savedCodes = repository.saveAll(promoCodes);
//        return savedCodes.stream().map(this::toResponse).toList();
//    }

    @Override
    public String generatePromoCodes() {
        return "SUMMER20";
    }

    @Override
    public PromoCodeResponse updatePromoCode(String pId, PromoCodeRequest request) {
        PromoCode promoCode = repository.findByPidAndIsActiveTrue(pId)
                .orElseThrow(() -> new EntityNotFoundException("Promo code not found"));

        // Check if code is being changed and if new code exists
        if (!promoCode.getCode().equals(request.getCode()) &&
                repository.existsByCodeAndIsActiveTrue(request.getCode())) {
            throw new IllegalArgumentException("Promo code already exists");
        }

        updateEntity(promoCode, request);
        promoCode = repository.save(promoCode);
        return toResponse(promoCode);
    }

    @Override
    public void deactivatePromoCode(String pId) {
        PromoCode promoCode = repository.findByPidAndIsActiveTrue(pId)
                .orElseThrow(() -> new EntityNotFoundException("Promo code not found"));

        promoCode.setIsActive(false);
        repository.save(promoCode);
    }

    @Override
    public List<PromoCode> getUserWiseUsedPromos(String userId) {

        Users user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceAccessException("User not found"));

        return repository.getPromosUsedByUser(userId);

    }

    private String generateUniqueCode(String prefix) {
        String code;
        do {
            String randomPart = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            code = prefix + randomPart;
        } while (repository.existsByCodeAndIsActiveTrue(code));

        return code;
    }

    private PromoCode toEntity(PromoCodeRequest request) {
        PromoCode promoCode = new PromoCode();
        promoCode.setCode(request.getCode());
        promoCode.setIsSingleUse(request.getIsSingleUse());
        promoCode.setIsUserSpecific(request.getIsUserSpecific());

        if(Objects.nonNull(request.getUserSpecificId()))
        {
            Users user = userRepository.findByUserId(request.getUserSpecificId())
                    .orElseThrow(() -> new ResourceAccessException("User with ID " + request.getUserSpecificId() + " not found"));
            promoCode.setUserSpecific(user);
        }

        promoCode.setCodeType(request.getCodeType());
        promoCode.setMaxUse(request.getMaxUse());
        promoCode.setIsActive(true);
        return promoCode;
    }

    private void updateEntity(PromoCode promoCode, PromoCodeRequest request) {
        promoCode.setCode(request.getCode());
        promoCode.setIsSingleUse(request.getIsSingleUse());
        promoCode.setIsUserSpecific(request.getIsUserSpecific());
        promoCode.setCodeType(request.getCodeType());
        promoCode.setMaxUse(request.getMaxUse());
    }

    private PromoCodeResponse toResponse(PromoCode promoCode) {
        PromoCodeResponse response = new PromoCodeResponse();
        response.setId(promoCode.getId());
        response.setPid(promoCode.getPid());
        response.setCode(promoCode.getCode());
        response.setIsActive(promoCode.getIsActive());
        response.setIsSingleUse(promoCode.getIsSingleUse());
        response.setIsUserSpecific(promoCode.getIsUserSpecific());
        response.setUserSpecificId(promoCode.getUserSpecific() != null ? promoCode.getUserSpecific().getId() : null);
        response.setCodeType(promoCode.getCodeType());
        response.setMaxUse(promoCode.getMaxUse());
        response.setCurrentUses(promoCode.getCurrentUses());
        response.setFirstUsedAt(promoCode.getFirstUsedAt());
        response.setLastUsedAt(promoCode.getLastUsedAt());
        response.setCreatedAt(promoCode.getCreatedAt());
        response.setCreatedBy(promoCode.getCreatedBy());
        return response;
    }

    @Override
    public PromoCodeResponse getPromoByPID(String pid) {
        PromoCode promoCode = repository.findByPid(pid)
                .orElseThrow(() -> new EntityNotFoundException("Promo code not found"));
        return toResponse(promoCode);
    }
}
