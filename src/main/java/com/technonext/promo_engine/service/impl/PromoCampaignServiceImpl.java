package com.technonext.promo_engine.service.impl;

import com.technonext.promo_engine.exception.BadRequestAlertException;
import com.technonext.promo_engine.model.common.PaginatedResponse;
import com.technonext.promo_engine.model.dto.request.CampaignWithPointsFilterDTO;
import com.technonext.promo_engine.model.dto.request.PromoCampaignRequest;
import com.technonext.promo_engine.model.dto.request.UserSegmentRequest;
import com.technonext.promo_engine.model.dto.response.*;
import com.technonext.promo_engine.model.entity.*;
import com.technonext.promo_engine.model.enums.SegmentType;
import com.technonext.promo_engine.model.enums.TimeSlot;
import com.technonext.promo_engine.redis.service.RedisService;
import com.technonext.promo_engine.repository.*;
import com.technonext.promo_engine.service.PromoCampaignService;
import com.technonext.promo_engine.service.UserSegmentService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Log4j2
@RequiredArgsConstructor
public class PromoCampaignServiceImpl implements PromoCampaignService {

    private final DiscountRuleRepository discountRuleRepository;
    private final PromoCampaignRepository promoCampaignRepository;
    private final PromoCodeRepository promoCodeRepository;
    private final UserSegmentRepository userSegmentRepository;
    private final ServiceClassRepository serviceClassRepository;
    private final RedisService redisService;
    private final PromoUsageServiceImpl promoUsageService;
    private final UserSegmentService userSegmentService;

    @Override
    @Transactional
    public PromoCampaignResponse createOrUpdateCampaign(PromoCampaignRequest promoCampaignRequest) {

        DiscountRule discountRule = getDiscountRule(promoCampaignRequest.getDiscountRulePid());

        checkIsPurchasable(promoCampaignRequest);

        validatePromoCode(promoCampaignRequest.getPromoCodePids());

        PromoCampaign promoCampaign = populatePromoCampaignEntity(promoCampaignRequest, discountRule);

        mapTimeSlotToEntity(promoCampaignRequest, promoCampaign);

        if (Boolean.TRUE.equals(promoCampaignRequest.getIsPurchasable())) {
            UserSegmentResponse pointsSegmentResponse = createPointsSegment(promoCampaignRequest, promoCampaign);
            promoCampaign.setTargetSegments(new String[]{pointsSegmentResponse.getPid()});
            promoCampaignRepository.save(promoCampaign);
            markSegmentAsUsedForPoints(pointsSegmentResponse.getPid());
        } else {
            promoCampaignRepository.save(promoCampaign);
        }

        return toResponse(promoCampaign);
    }

    private void checkIsPurchasable(PromoCampaignRequest promoCampaignRequest) {

        Boolean isPurchasable = promoCampaignRequest.getIsPurchasable();

        if (Boolean.TRUE.equals(isPurchasable)) {

            if (promoCampaignRequest.getRequiredPoints() == null || promoCampaignRequest.getRequiredPoints() <= 0) {
                throw new BadRequestAlertException(
                        "Required points must be greater than 0",
                        "promoService",
                        "invalidPromoCampaign"
                );
            }

            if (promoCampaignRequest.getTargetSegmentPids() != null && promoCampaignRequest.getTargetSegmentPids().length > 0) {
                throw new BadRequestAlertException(
                        "Target segment must not be provided for points campaign",
                        "promoService",
                        "invalidPromoCampaign"
                );
            }

        } else {
            validateNonPointsCampaignSegments(promoCampaignRequest.getTargetSegmentPids());
        }

    }

    private void mapTimeSlotToEntity(PromoCampaignRequest request, PromoCampaign entity) {

        entity.setTimeSlot(request.getTimeSlot());

        if (request.getTimeSlot() == TimeSlot.CUSTOM) {
            // Validate custom times are provided
            if (request.getCustomStartTime() == null || request.getCustomEndTime() == null) {
                throw new IllegalArgumentException("Custom start and end times are required for CUSTOM time slot");
            }

            // Validate start time is before end time
            if (!request.getCustomStartTime().isBefore(request.getCustomEndTime())) {
                throw new IllegalArgumentException("Start time must be before end time");
            }

            // Validate time range is reasonable (optional - adjust as needed)
            if (request.getCustomStartTime().equals(request.getCustomEndTime())) {
                throw new IllegalArgumentException("Start time and end time cannot be the same");
            }

            entity.setDailyStartTime(request.getCustomStartTime());
            entity.setDailyEndTime(request.getCustomEndTime());
        } else {
            // Set predefined times for reference/queries
            entity.setDailyStartTime(request.getTimeSlot().getStartTime());
            entity.setDailyEndTime(request.getTimeSlot().getEndTime());
        }
    }

    private List<PromoCode> getPromoCodes(List<String> promoCodePids) {
        if (Objects.nonNull(promoCodePids) && !promoCodePids.isEmpty()) {
            return promoCodeRepository.findAllByPidIn(promoCodePids);
        }
        return new ArrayList<>();
    }

    private List<ServiceClass> getAllowedServiceClasses(List<Long> allowedServicesIds) {
        List<ServiceClass> serviceClasses = new ArrayList<>();

        if (Objects.nonNull(allowedServicesIds) && !allowedServicesIds.isEmpty()) {
            for (Long serviceId : allowedServicesIds) {
                ServiceClass serviceClass = serviceClassRepository.findById(serviceId)
                        .orElseThrow(() -> new EntityNotFoundException("Service class not found with ID: " + serviceId));
                serviceClasses.add(serviceClass);
            }
        }

        if(serviceClasses.isEmpty())
        {
            Object serviceId = redisService.get("all");
            if (serviceId == null) {
                log.warn("No available service classes found");
                return null;
            }
            ServiceClass serviceClass = serviceClassRepository.findById(Long.parseLong(serviceId.toString()))
                    .orElseThrow(() -> new EntityNotFoundException("Service class not found with ID: " + serviceId));
            serviceClasses.add(serviceClass);
        }

        return serviceClasses;
    }

    @Override
    public PromoCampaignResponse getCampaignByPid(String pid) {
        PromoCampaign promoCampaign = promoCampaignRepository.findByPid(pid).orElseThrow(EntityNotFoundException::new);
        return toResponse(promoCampaign);
    }

    @Override
    public PaginatedResponse<PromoCampaignResponse> getAllCampaigns(Pageable pageable) {
        return PaginatedResponse.from(promoCampaignRepository.findAll(pageable)
                .map(this::toResponse));
    }

    private DiscountRule getDiscountRule(String discountRulePid) {
        return discountRuleRepository.findByPid(discountRulePid)
                .orElseThrow(() -> new EntityNotFoundException("Discount rule not found"));
    }

    private void validateTargetSegments(String[] targetSegments) {
        if (Objects.nonNull(targetSegments)) {
            List<String> invalidSegmentIds = Arrays.stream(targetSegments)
                    .filter(segmentId -> !userSegmentRepository.existsByPid(segmentId))
                    .toList();

            if (!invalidSegmentIds.isEmpty()) {
                throw new IllegalArgumentException("Invalid segment IDs: " + invalidSegmentIds);
            }
        }
    }

    private void validatePromoCode(List<String> promoCodePids) {
        if (Objects.nonNull(promoCodePids) && !promoCodePids.isEmpty()) {
            for (String promoCodePid : promoCodePids) {
                boolean isCodeExist = promoCodeRepository.existsByPidAndIsActiveTrue(promoCodePid);
                if (!isCodeExist) {
                    throw new IllegalArgumentException("Promo code does not exist: " + promoCodePid);
                }
            }
        }
    }

    private PromoCampaign populatePromoCampaignEntity(PromoCampaignRequest promoCampaignRequest, DiscountRule discountRule) {
        PromoCampaign promoCampaign;

        if (Objects.nonNull(promoCampaignRequest.getCampaignPid())) {
            promoCampaign = promoCampaignRepository.findByPid(promoCampaignRequest.getCampaignPid())
                    .orElseThrow(() -> new EntityNotFoundException("PromoCampaign not found for ID: " + promoCampaignRequest.getCampaignPid()));
        } else {
            promoCampaign = new PromoCampaign();
        }

        promoCampaign.setCode(promoCampaignRequest.getCode());
        promoCampaign.setName(promoCampaignRequest.getName());
        promoCampaign.setDescription(promoCampaignRequest.getDescription());
        promoCampaign.setPromoType(promoCampaignRequest.getPromoType());
        promoCampaign.setPriority(promoCampaignRequest.getPriority());
        promoCampaign.setStartDate(promoCampaignRequest.getStartDate());
        promoCampaign.setEndDate(promoCampaignRequest.getEndDate());
        promoCampaign.setImageUrl(promoCampaignRequest.getImageUrl());
        promoCampaign.setShortText(promoCampaignRequest.getShortText());

        promoCampaign.setTimezone(promoCampaignRequest.getTimezone());
        if(Boolean.FALSE.equals(promoCampaignRequest.getIsPurchasable()))
        {
            promoCampaign.setTargetSegments(promoCampaignRequest.getTargetSegmentPids());
        }
        promoCampaign.setTargetCities(promoCampaignRequest.getTargetCities());
        promoCampaign.setTargetVehicleTypes(promoCampaignRequest.getTargetVehicleTypes());
        promoCampaign.setTargetPickUpZones(promoCampaignRequest.getTargetPickUpZones());
        promoCampaign.setTargetDropOffZones(promoCampaignRequest.getTargetDropOffZones());

        promoCampaign.setMaxUsesPerUser(promoCampaignRequest.getMaxUsesPerUser());
        promoCampaign.setMaxUsesPerDay(promoCampaignRequest.getMaxUsesPerDay());
        promoCampaign.setMaxTotalUses(promoCampaignRequest.getMaxTotalUses());
        promoCampaign.setAllowedPaymentMethods(promoCampaignRequest.getAllowedPaymentMethods());
        promoCampaign.setExcludedPaymentMethods(promoCampaignRequest.getExcludedPaymentMethods());
        promoCampaign.setMinUserAgeDays(promoCampaignRequest.getMinUserAgeDays());
        promoCampaign.setMaxUserLifetimeTrips(promoCampaignRequest.getMaxUserLifetimeTrips());

        promoCampaign.setStackableWithCampaigns(promoCampaignRequest.getStackableWithCampaigns());
        promoCampaign.setMutuallyExclusiveCampaigns(promoCampaignRequest.getMutuallyExclusiveCampaigns());
        promoCampaign.setBudgetLimit(promoCampaignRequest.getBudgetLimit());
        promoCampaign.setCurrentSpend(promoCampaignRequest.getCurrentSpend());
        promoCampaign.setCostPerAcquisitionTarget(promoCampaignRequest.getCostPerAcquisitionTarget());

        promoCampaign.setApprovedBy(promoCampaignRequest.getApprovedBy());
        promoCampaign.setApprovedAt(promoCampaignRequest.getApprovedAt());
        promoCampaign.setStatus(promoCampaignRequest.getStatus());

        promoCampaign.setDiscountRule(discountRule);
        promoCampaign.setSpecialConditions(promoCampaignRequest.getSpecialConditions());
        promoCampaign.setConditions(promoCampaignRequest.getConditions());


        List<ServiceClass> serviceClasses = getAllowedServiceClasses(promoCampaignRequest.getAllowedServices());

        List<PromoCode> promoCodes = getPromoCodes(promoCampaignRequest.getPromoCodePids());

        promoCampaign.setPromoCodes(promoCodes);

        promoCampaign.setAllowedServices(serviceClasses);

        promoCampaign.setIsPurchasable(promoCampaignRequest.getIsPurchasable());
        promoCampaign.setRequiredPoints(promoCampaignRequest.getRequiredPoints());

        return promoCampaign;
    }

    public PromoCampaignResponse toResponse(PromoCampaign promoCampaign) {
        PromoCampaignResponse response = new PromoCampaignResponse();

        response.setCampaignId(promoCampaign.getId());
        response.setCampaignPid(promoCampaign.getPid());
        response.setCode(promoCampaign.getCode());
        response.setName(promoCampaign.getName());
        response.setDescription(promoCampaign.getDescription());
        response.setPromoType(promoCampaign.getPromoType());
        response.setImageUrl(promoCampaign.getImageUrl());
        response.setShortText(promoCampaign.getShortText());
        response.setTargetSegments(promoCampaign.getTargetSegments());
        response.setTargetCities(promoCampaign.getTargetCities());
        response.setDiscountRulePid(promoCampaign.getDiscountRule() != null ? promoCampaign.getDiscountRule().getPid() : null);
        response.setPriority(promoCampaign.getPriority());
        response.setStartDate(promoCampaign.getStartDate());
        response.setEndDate(promoCampaign.getEndDate());
        response.setTimeSlot(promoCampaign.getTimeSlot());
        response.setCustomStartTime(promoCampaign.getDailyStartTime());
        response.setCustomEndTime(promoCampaign.getDailyEndTime());
        response.setTimezone(promoCampaign.getTimezone());
        response.setTargetVehicleTypes(promoCampaign.getTargetVehicleTypes());
        response.setTargetPickUpZones(promoCampaign.getTargetPickUpZones());
        response.setTargetDropOffZones(promoCampaign.getTargetDropOffZones());
        response.setMaxUsesPerUser(promoCampaign.getMaxUsesPerUser());
        response.setMaxUsesPerDay(promoCampaign.getMaxUsesPerDay());
        response.setMaxTotalUses(promoCampaign.getMaxTotalUses());
        response.setAllowedPaymentMethods(promoCampaign.getAllowedPaymentMethods());
        response.setExcludedPaymentMethods(promoCampaign.getExcludedPaymentMethods());
        response.setMinUserAgeDays(promoCampaign.getMinUserAgeDays());
        response.setMaxUserLifetimeTrips(promoCampaign.getMaxUserLifetimeTrips());
        response.setStackableWithCampaigns(promoCampaign.getStackableWithCampaigns());
        response.setMutuallyExclusiveCampaigns(promoCampaign.getMutuallyExclusiveCampaigns());
        response.setBudgetLimit(promoCampaign.getBudgetLimit());
        response.setCurrentSpend(promoCampaign.getCurrentSpend());
        response.setCostPerAcquisitionTarget(promoCampaign.getCostPerAcquisitionTarget());
        response.setApprovedBy(promoCampaign.getApprovedBy());
        response.setApprovedAt(promoCampaign.getApprovedAt());
        response.setSpecialConditions(promoCampaign.getSpecialConditions());
        response.setStatus(promoCampaign.getStatus().toString().toLowerCase());
        response.setConditions(promoCampaign.getConditions());
        response.setAllowedServices(promoCampaign.getAllowedServices().stream().map(ServiceClass::getId).toList());
        response.setPromoCodePids(promoCampaign.getPromoCodes().stream().map(PromoCode::getPid).toList());
        response.setIsPurchasable(promoCampaign.getIsPurchasable());
        response.setRequiredPoints(promoCampaign.getRequiredPoints());
        return response;
    }

    @Override
    public PaginatedResponse<CampaignsWithPoints> getAllCampaignsWithPoints(Pageable pageable) {

        LocalDateTime currentDate = LocalDateTime.now();
        List<CampaignProjection> campaignProjections = promoCampaignRepository.findEligibleCampaignsNativeWithPoints(currentDate);

        Map<String, List<CampaignProjection>> groupedByCampaignAndPromoCode = campaignProjections.stream()
                .collect(Collectors.groupingBy(campaignProjection ->
                        campaignProjection.getCampaignId() + "_" + campaignProjection.getPromoCode()
                ));

        List<CampaignsWithPoints> campaignsWithPoints = groupedByCampaignAndPromoCode.values().stream()
                .map(this::mapToCampaignsWithPoints)
                .collect(Collectors.toList());

        Page<CampaignsWithPoints> page = toPage(campaignsWithPoints, pageable);
        return PaginatedResponse.from(page);
    }

    @Override
    public List<CampaignsWithPoints> getAllFilteredCampaignsWithPoints(List<CampaignWithPointsFilterDTO> filters) {

        LocalDateTime currentDate = LocalDateTime.now();

        List<CampaignProjection> campaignProjections =
                promoCampaignRepository.findEligibleCampaignsNativeWithPoints(currentDate);

        Map<String, List<CampaignProjection>> groupedByCampaignAndPromoCode =
                campaignProjections.stream()
                        .collect(Collectors.groupingBy(cp ->
                                cp.getCampaignId() + "_" + cp.getPromoCode()
                        ));

        return groupedByCampaignAndPromoCode.values().stream()
                        .map(this::mapToCampaignsWithPoints)
                        .filter(cwp -> matchesAnyFilter(cwp, filters))
                        .toList();
    }


    private CampaignsWithPoints mapToCampaignsWithPoints(List<CampaignProjection> projections) {
        CampaignProjection firstProjection = projections.getFirst(); // Use first for rule details

        // Create the rule (same for all projections in this group)
        AvailablePromoRule rule = promoUsageService.convertToAvailablePromoRule(convertProjectionToDto(firstProjection));

        // Extract all service combinations for this campaign
        List<ServiceTypeOptionDto> serviceTypeOptions = projections.stream()
                .map(p -> new ServiceTypeOptionDto(p.getServiceType(), p.getServiceOption()))
                .distinct() // Remove duplicates if any
                .toList();

        return new CampaignsWithPoints(rule, serviceTypeOptions, firstProjection.getRequiredPoints());
    }

    private <T> Page<T> toPage(List<T> list, Pageable pageable) {
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), list.size());

        List<T> content = start >= list.size()
                ? Collections.emptyList()
                : list.subList(start, end);

        return new PageImpl<>(content, pageable, list.size());
    }

    private CampaignEligibilityDto convertProjectionToDto(CampaignProjection projection) {
        return new CampaignEligibilityDto(
                projection.getCampaignId(),
                projection.getCampaignName(),
                projection.getDescription(),
                projection.getConditions(),
                projection.getPromoType(),
                projection.getExpiryDate(),
                projection.getImageUrl(),
                projection.getShortText(),
                projection.getRequiredPoints(),
                projection.getDiscountRuleName(),
                projection.getDiscountType(),
                projection.getDiscountValue(),
                projection.getMaxDiscountCap(),
                projection.getMinFareThreshold(),
                projection.getRequiresPromoCode(),
                projection.getServiceClassId(),
                projection.getNormalizedName(),
                projection.getServiceType(),
                projection.getServiceOption(),
                projection.getScheduleType(),
                projection.getTripType(),
                projection.getBookingType(),
                projection.getServiceCategory(),
                projection.getPromoCode()
        );
    }

    private void validateNonPointsCampaignSegments(String[] targetSegmentPids) {

        if (targetSegmentPids == null || targetSegmentPids.length == 0) {
            return;
        }

        for (String segmentPid : targetSegmentPids) {

            UserSegment segment = userSegmentRepository.findByPid(segmentPid)
                    .orElseThrow(() -> new BadRequestAlertException(
                            "Segment not found",
                            "promoService",
                            "invalidPromoCampaign"
                    ));

            if (Objects.equals(segment.getSegmentType(), SegmentType.POINTS)) {
                throw new BadRequestAlertException(
                        "Segments used for points cannot be used in non-points campaigns",
                        "promoService",
                        "invalidPromoCampaign"
                );
            }
        }
    }

    private void markSegmentAsUsedForPoints(String segmentPid) {

        UserSegment segment = userSegmentRepository.findByPid(segmentPid)
                .orElseThrow(() -> new EntityNotFoundException("Segment not found"));

        segment.setUsedForPoints(true);
        userSegmentRepository.save(segment);
    }

    private UserSegmentResponse createPointsSegment(PromoCampaignRequest request, PromoCampaign promoCampaign) {

        if(Objects.nonNull(request.getCampaignPid())) {
            UserSegment userSegment = userSegmentRepository.findByPid(promoCampaign.getTargetSegments()[0])
                    .orElseThrow(() -> new BadRequestAlertException(
                            "Segment not found",
                            "promoService",
                            "invalidPromoCampaign"
                    ));
            userSegment.setName("POINTS_SEGMENT_" + request.getCode());
            userSegmentRepository.save(userSegment);
            UserSegmentResponse response = new UserSegmentResponse();
            response.setPid(userSegment.getPid());
            return response;
        }

        UserSegmentRequest segmentRequest = new UserSegmentRequest();
        segmentRequest.setName("POINTS_SEGMENT_" + request.getCode());
        segmentRequest.setDescription("Auto-created segment for points campaign");
        segmentRequest.setSegmentType(SegmentType.POINTS);
        segmentRequest.setIsActive(true);

        segmentRequest.setCriteria(Map.of("type", "POINTS_CAMPAIGN"));

        return userSegmentService.createUserSegment(segmentRequest);
    }

    private boolean matchesAnyFilter(
            CampaignsWithPoints campaign,
            List<CampaignWithPointsFilterDTO> filters
    ) {
        if (filters == null || filters.isEmpty()) {
            return true; // no filtering
        }

        AvailablePromoRule rule = campaign.getAvailablePromoRule();

        return filters.stream().anyMatch(filter ->
                Objects.equals(filter.getPromoCode(), rule.getPromoCode())
        );
    }
}
