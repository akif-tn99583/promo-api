package com.technonext.promo_engine.service.impl;

import com.technonext.promo_engine.clientService.walletService.*;
import com.technonext.promo_engine.clientService.walletService.request.TransactionRequest;
import com.technonext.promo_engine.clientService.walletService.walletEnum.*;
import com.technonext.promo_engine.exception.BadRequestAlertException;
import com.technonext.promo_engine.model.common.PaginatedResponse;
import com.technonext.promo_engine.model.dto.request.*;
import com.technonext.promo_engine.model.dto.response.*;
import com.technonext.promo_engine.model.entity.*;
import com.technonext.promo_engine.model.enums.DiscountType;
import com.technonext.promo_engine.model.enums.UsageStatus;
import com.technonext.promo_engine.model.enums.UserSegmentActionType;
import com.technonext.promo_engine.redis.service.RedisService;
import com.technonext.promo_engine.repository.*;
import com.technonext.promo_engine.security.util.SecurityUtils;
import com.technonext.promo_engine.service.PromoUsageService;
import com.technonext.promo_engine.service.UserBlacklistService;
import com.technonext.promo_engine.service.UserSegmentManageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.ResourceAccessException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@Service
@Log4j2
@RequiredArgsConstructor
public class PromoUsageServiceImpl implements PromoUsageService {

    private static final String GLOBAL_SERVICE_KEY = "all";
    private static final String AVAILABLE_PROMO_CACHE_KEY = "available_promo:";
    private static final Duration CACHE_EXPIRY_DURATION = Duration.ofMinutes(10);
    private static final String CURRENCY_BDT = " BDT";

    private final PromoCampaignRepository promoCampaignRepository;
    private final RedisService redisService;
    private final UserBlacklistService userBlacklistService;
    private final UserSegmentMembershipRepository userSegmentMembershipRepository;
    private final PromoCampaignRepository campaignRepository;
    private final PromoCodeRepository promoCodeRepository;
    private final UserRepository userRepository;
    private final PromoUsageRepository promoUsageRepository;
    private final SecurityUtils securityUtils;
    private final UserSegmentManageService userSegmentManageService;
    private final WalletServiceClient walletServiceClient;

    @Override
    public PaginatedResponse<UserServiceWiseRule> getUserPromos(String manualCode, Pageable pageable) {

        //TODO: caching and manual code implemnetation left

        String currentUserId = securityUtils.getCurrentUserId();
        // Check if user is globally blacklisted
        List<String> blackListedCampaignPids = userBlacklistService.getBlacklistedCampaignIds(currentUserId, LocalDateTime.now());

        if (blackListedCampaignPids.contains(null)) {
            log.warn("User {} is globally blacklisted", currentUserId);
            return PaginatedResponse.from(Page.empty(pageable));
        }

        // Get user segments
        String[] userSegmentPids = userSegmentMembershipRepository.findUserSegmentIdsByUserId(currentUserId);
        if (userSegmentPids.length == 0) {
            log.info("No user segments found for user: {}", currentUserId);
            return PaginatedResponse.from(Page.empty(pageable));
        }

        // Fetch eligible campaigns
        List<CampaignProjection> projections = promoCampaignRepository
                .findEligibleCampaignsNativeForUser(
                        userSegmentPids,
                        blackListedCampaignPids,
                        currentUserId,
                        LocalTime.now(),
                        LocalDate.now()
                );

        if (manualCode != null && !manualCode.trim().isEmpty()) {
            projections = projections.stream()
                    .filter(p -> p.getPromoCode().equals(manualCode))
                    .collect(Collectors.toList());
        }

        // Group by campaignId and promoCode
        Map<String, List<CampaignProjection>> groupedByCampaignAndPromoCode = projections.stream()
                .collect(Collectors.groupingBy(campaignProjection ->
                        campaignProjection.getCampaignId() + "_" + campaignProjection.getPromoCode()
                ));

        List<UserServiceWiseRule> userServiceWiseRules = groupedByCampaignAndPromoCode.values().stream()
                .map(this::mapToUserServiceWiseRule)
                .collect(Collectors.toList());

        Page<UserServiceWiseRule> page = toPage(userServiceWiseRules, pageable);

        return PaginatedResponse.from(page);
    }

    @Override
    public GetAvailablePromoRes getServiceWiseAvailablePromo(GetAvailablePromoReq request) {

        // Get service class IDs
        List<Long> serviceClassIds = getServiceIds(request);
        if (serviceClassIds.isEmpty()) {
            log.warn("No valid service class IDs found for request: {}", request);
//            serviceClassIds.add(Long.parseLong(redisService.get(GLOBAL_SERVICE_KEY).toString()));
        }

        // Check if user is globally blacklisted
        List<String> blackListedCampaignPids = userBlacklistService.getBlacklistedCampaignIds(request.getUserId(), LocalDateTime.now());

        if (blackListedCampaignPids.contains(null)) {
            return buildEmptyResponse(request, "blacklisted campaign found");
        }

        // Get user segments
        String[] userSegmentPids = userSegmentMembershipRepository.findUserSegmentIdsByUserId(request.getUserId());
        if (userSegmentPids.length == 0) {
            log.info("No user segments found for user: {}", request.getUserId());
            return buildEmptyResponse(request, "No user segments found");
        }

        // Fetch eligible campaigns
        //TODO: handle refactored zone case
        String pickupZone = null;
        String dropoffZone = null;

        List<CampaignProjection> projections = promoCampaignRepository
                .findEligibleCampaignsNative(
                        serviceClassIds,
                        userSegmentPids,
                        blackListedCampaignPids,
                        request.getUserId(),
                        LocalTime.now(),
                        LocalDate.now(),
                        pickupZone,
                        dropoffZone
                );

        List<CampaignEligibilityDto> campaignData = projections.stream()
                .map(this::convertProjectionToDto)
                .collect(Collectors.toList());

        if (campaignData.isEmpty()) {
            log.info("No eligible campaigns found for user: {}", request.getUserId());
            return buildEmptyResponse(request, "No eligible campaigns found");
        }

        // Build service-wise rules
        List<ServiceWiseRule> serviceWiseRules = buildServiceWiseRules(campaignData);

        // Cache user-specific promos
        List<AvailablePromoRule> allPromos = serviceWiseRules.stream()
                .flatMap(rule -> rule.getAvailablePromoRules().stream())
                .toList();
        cacheUserSpecificPromos(allPromos, request.getUserId());

        log.info("Found {} service-wise rules for user: {}", serviceWiseRules.size(), request.getUserId());

        return GetAvailablePromoRes.builder()
                .promoSearchId(request.getTripSearchId())
                .userId(request.getUserId())
                .hasAvailablePromos(true)
                .serviceWiseRules(serviceWiseRules)
                .message("Promos available")
                .build();
    }


    private List<Long> getServiceIds(GetAvailablePromoReq request) {
        try {
            return normalizeServiceClasses(request.getServices())
                    .stream()
                    .map(normalizedName -> {
                        Object serviceId = redisService.get(normalizedName);
                        if (serviceId == null) {
                            log.warn("Service ID not found in Redis for normalized name: {}", normalizedName);
                            return null;
                        }
                        return Long.parseLong(serviceId.toString());
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error getting service IDs for request: {}", request, e);
            return Collections.emptyList();
        }
    }

    private List<String> normalizeServiceClasses(List<ServiceClass> serviceClasses) {
        if (serviceClasses == null || serviceClasses.isEmpty()) {
            return Collections.emptyList();
        }

        return serviceClasses.stream()
                .filter(Objects::nonNull)
                .map(this::normalizeServiceClass)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    private String normalizeServiceClass(ServiceClass serviceClass) {
        try {
            return String.join("_",
                    (serviceClass.getServiceType().name()).toLowerCase(),
                    (serviceClass.getServiceOption().name()).toLowerCase(),
                    (serviceClass.getScheduleType().name()).toLowerCase(),
                    (serviceClass.getTripType().name()).toLowerCase(),
                    (serviceClass.getBookingType().name()).toLowerCase(),
                    (serviceClass.getServiceCategory().name()).toLowerCase()
            );
        } catch (Exception e) {
            log.error("Error normalizing service class: {}", serviceClass, e);
            return null;
        }
    }

    private UserServiceWiseRule mapToUserServiceWiseRule(List<CampaignProjection> projections) {
        CampaignProjection firstProjection = projections.getFirst(); // Use first for rule details

        // Create the rule (same for all projections in this group)
        AvailablePromoRule rule = convertToAvailablePromoRule(convertProjectionToDto(firstProjection));

        // Extract all service combinations for this campaign
        List<ServiceTypeOptionDto> serviceTypeOptions = projections.stream()
                .map(p -> new ServiceTypeOptionDto(p.getServiceType(), p.getServiceOption()))
                .distinct() // Remove duplicates if any
                .collect(Collectors.toList());

        return new UserServiceWiseRule(rule, serviceTypeOptions);
    }

    private void cacheUserSpecificPromos(List<AvailablePromoRule> availablePromoRules, String userId) {
        try {
            redisService.setWithExpiry(AVAILABLE_PROMO_CACHE_KEY + userId, availablePromoRules, CACHE_EXPIRY_DURATION);
            log.debug("Cached {} promo rules for user: {}", availablePromoRules.size(), userId);
        } catch (Exception e) {
            log.error("Error caching promos for user: {}", userId, e);
        }
    }

    private UserPromoListRes buildEmptyResponse(String userId, String message) {
        return UserPromoListRes.builder()
//                .userId(userId)
                .userServiceWiseRules(Collections.emptyList())
//                .message(message)
                .build();
    }

    private GetAvailablePromoRes buildEmptyResponse(GetAvailablePromoReq request, String message) {
        return GetAvailablePromoRes.builder()
                .promoSearchId(request.getTripSearchId())
                .userId(request.getUserId())
                .hasAvailablePromos(false)
                .serviceWiseRules(Collections.emptyList())
                .message(message)
                .build();
    }

    private List<ServiceWiseRule> buildServiceWiseRules(List<CampaignEligibilityDto> campaignData) {
        if (campaignData == null || campaignData.isEmpty()) {
            return Collections.emptyList();
        }

        // Group campaigns by normalized name
        Map<String, List<CampaignEligibilityDto>> campaignsByService = campaignData.stream()
                .collect(Collectors.groupingBy(CampaignEligibilityDto::getNormalizedName));

        // Extract global rules that apply to all services
        List<AvailablePromoRule> globalPromoRules = campaignsByService
                .getOrDefault(GLOBAL_SERVICE_KEY, Collections.emptyList())
                .stream()
                .map(this::convertToAvailablePromoRule)
                .collect(Collectors.toList());

        log.info("Found {} global promo rules", globalPromoRules.size());

        // Build service-specific rules
        var results = new ArrayList<>(campaignsByService.entrySet().stream()
                .filter(entry -> !GLOBAL_SERVICE_KEY.equals(entry.getKey()))
                .map(entry -> buildServiceWiseRule(entry.getKey(), entry.getValue(), globalPromoRules))
                .toList());
        if (results.isEmpty()) {
            results.add(new ServiceWiseRule(new ServiceClass(), globalPromoRules));
        }
        return results;
    }

    private ServiceWiseRule buildServiceWiseRule(String normalizedName,
                                                 List<CampaignEligibilityDto> campaigns,
                                                 List<AvailablePromoRule> globalPromoRules) {
        if (campaigns.isEmpty()) {
            throw new IllegalArgumentException("Campaign list cannot be empty for service: " + normalizedName);
        }

        // Build ServiceClass from the first campaign (assuming all campaigns have the same service class info)
        ServiceClass serviceClass = buildServiceClass(campaigns.getFirst());

        // Convert campaigns to promo rules
        List<AvailablePromoRule> serviceSpecificRules = campaigns.stream()
                .map(this::convertToAvailablePromoRule)
                .toList();

        // Combine service-specific and global rules
        List<AvailablePromoRule> allRules = new ArrayList<>(serviceSpecificRules);
        allRules.addAll(globalPromoRules);

        log.debug("Built {} promo rules ({} service-specific + {} global) for service: {}",
                allRules.size(), serviceSpecificRules.size(), globalPromoRules.size(), normalizedName);

        return new ServiceWiseRule(serviceClass, allRules);
    }

    private ServiceClass buildServiceClass(CampaignEligibilityDto dto) {
        ServiceClass serviceClass = new ServiceClass();
        serviceClass.setId(dto.getServiceClassId());
        serviceClass.setNormalizedName(dto.getNormalizedName());
        serviceClass.setServiceType(dto.getServiceType());
        serviceClass.setServiceOption(dto.getServiceOption());
        serviceClass.setScheduleType(dto.getScheduleType());
        serviceClass.setTripType(dto.getTripType());
        serviceClass.setBookingType(dto.getBookingType());
        serviceClass.setServiceCategory(dto.getServiceCategory());
        return serviceClass;
    }

    public AvailablePromoRule convertToAvailablePromoRule(CampaignEligibilityDto dto) {
        return new AvailablePromoRule(
                dto.getCampaignId(),
                dto.getCampaignName(),
                dto.getDescription(),
                dto.getConditions(),
                dto.getPromoCode(),
                dto.getPromoType(),
                buildDiscountDisplay(dto),
                dto.getExpiryDate(),
                buildDiscountRuleDto(dto),
                dto.getImageUrl(),
                dto.getShortText()
        );
    }

    private String buildDiscountDisplay(CampaignEligibilityDto dto) {
        if (dto.getDiscountType() == null || dto.getDiscountValue() == null) {
            log.warn("Invalid discount data for campaign: {}", dto.getCampaignId());
            return "Discount available";
        }

        return switch (dto.getDiscountType()) {
            case FLAT -> dto.getDiscountValue() + CURRENCY_BDT + " off";
            case PERCENTAGE -> {
                String display = dto.getDiscountValue() + "% off";
                if (dto.getMaxDiscountCap() != null) {
                    display += " (max " + dto.getMaxDiscountCap() + CURRENCY_BDT + ")";
                }
                yield display;
            }
            case FREE_RIDE -> "Free ride (up to " + dto.getDiscountValue() + CURRENCY_BDT + ")";
        };
    }

    private DiscountRuleDto buildDiscountRuleDto(CampaignEligibilityDto dto) {
        return new DiscountRuleDto(
                dto.getDiscountRuleName(),
                dto.getDiscountType(),
                dto.getDiscountValue(),
                dto.getMaxDiscountCap(),
                dto.getMinFareThreshold(),
                dto.getRequiresPromoCode()
        );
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


    public ValidatePromoResponse validatePromo(ValidatePromoRequest request) {

        Users user = userRepository.findByUserId(request.getUserId())
                .orElseThrow(() -> new BadRequestAlertException("User not found", "user", "userNotFound"));

        List<String> blackListedCampaignPids = userBlacklistService.getBlacklistedCampaignIds(request.getUserId(), LocalDateTime.now());

        if (blackListedCampaignPids.contains(null)) {
            return InvalidPromoResponse();
        }

        String[] userSegmentPids = userSegmentMembershipRepository.findUserSegmentIdsByUserId(request.getUserId());
        if (userSegmentPids.length == 0) {
            log.info("No user segments found for user: {}", request.getUserId());
            return InvalidPromoResponse();
        }


        ValidPromoCampaignProjection validPromoCampaignProjection = promoCampaignRepository.findPromoWithUsage(
                request.getCode(),
                request.getCampaignPid(),
                request.getUserId(),
                blackListedCampaignPids,
                userSegmentPids,
                LocalTime.now(),
                LocalDate.now()
        );

        if(Objects.isNull(validPromoCampaignProjection)) return InvalidPromoResponse();

        if (!validateUserAccountAgeAndTrips(user, validPromoCampaignProjection)) {
            return InvalidPromoResponse();
        }

        return ValidatePromoResponse.builder()
                .isValid(true)
                .build();
    }


    @Override
    @Transactional
    public ApplyPromoResponse applyPromoCode(ApplyPromoRequest request) {

        String currentUserId = request.getUserId();
        // First validate the promo code and get validation response
        ValidatePromoRequest validateRequest = new ValidatePromoRequest();
        validateRequest.setCode(request.getCode());
        validateRequest.setUserId(currentUserId);
        validateRequest.setCampaignPid(request.getCampaignPid());
        ValidatePromoResponse validationResponse = validatePromo(validateRequest);
        if (!validationResponse.getIsValid()) {
            throw new BadRequestAlertException("Invalid Promo Code or Promo Campaign", "promoService", "invalidPromoCode");
        }
        // Get the promo code and campaign
        PromoCode promoCode = promoCodeRepository.findByCodeAndIsActiveTrue(request.getCode())
                .orElseThrow(() -> new ResourceAccessException("Promo code not found or inactive"));

        PromoCampaign campaign = campaignRepository.findPromoCampaignByCodeDsl(request.getCode(), currentUserId, request.getCampaignPid());

        Users user = userRepository.findByUserId(currentUserId)
                .orElseThrow(() -> new ResourceAccessException("User not found"));


        // 1. Insert promo usage record
        PromoUsage promoUsage = new PromoUsage();
        promoUsage.setTripRequestId(request.getTripRequestId());
        promoUsage.setTripId(request.getTripId());
        promoUsage.setUser(user);
        promoUsage.setCampaign(campaign);
        promoUsage.setPromoCode(promoCode);

        // Financial details
        promoUsage.setOriginalFare(request.getOriginalFare());
        ApplyPromoResponse applyPromoResponse = getDiscountAmount(request, campaign);

        promoUsage.setDiscountAmount(applyPromoResponse.getDiscountAmount());
        promoUsage.setFinalFare(request.getOriginalFare().subtract(applyPromoResponse.getDiscountAmount()));

        // Trip context
        promoUsage.setPaymentMethod(request.getPaymentMethod());
        promoUsage.setVehicleType(request.getServiceClass().getServiceType().toString());

        // User context

        promoUsage.setUserLifetimeTripsAtTime(user.getLifetimeTrips());

        // Status tracking
        promoUsage.setStatus(UsageStatus.APPLIED);
        promoUsage.setAppliedAt(LocalDateTime.now());

        promoUsageRepository.save(promoUsage);

        // 2. Update promo code current uses
        promoCodeRepository.incrementCurrentUses(promoCode.getId());

        // 3. Update user daily usage - This is handled by the PromoUsage record we created above

        // 4. Update campaign current total uses
        campaignRepository.incrementCurrentTotalUses(campaign.getPid());

        // 4. Update campaign current total uses
        campaignRepository.incrementCurrentSpend(campaign.getPid(), applyPromoResponse.getDiscountAmount());

        //5. if its a point type promo then we will remove the user from the segment
        checkForPoints(campaign, user);


        TransactionRequest transactionRequest = TransactionRequest.builder()
                .balanceType(BalanceType.DIGITAL)
                .lastTransactionAmount(applyPromoResponse.getDiscountAmount())
                .flowDirection(FlowDirection.DRIVER_DIGITAL_CASH_IN)
                .paymentMethod(PaymentMethod.WALLET)
                .reason("Due to Promo Code usage")
                .transactionType(TransactionType.PROMO)
                .referenceType(campaign.getPromoType().name())
                .referenceId(promoCode.getCode())
                .tripId(promoUsage.getTripId())
                .serviceSource(ServiceSource.PROMO)
                .build();

        try {
            walletServiceClient.createTransaction(transactionRequest, securityUtils.getCurrentAccessTokenWithBearerPrefix());
        } catch (Exception e) {
            log.warn("Error while creating transaction for promo usage: {}", promoUsage.getPid(), e);
        }

        return applyPromoResponse;
    }

    private void checkForPoints(PromoCampaign campaign, Users user) {
        if(campaign.getIsPurchasable())
        {
            userSegmentManageService.assignOrRemoveUserFromSegments(
                    new AssignOrRemoveUserToSegmentRequest(
                            user.getUserId(),
                            List.of(campaign.getTargetSegments()),
                            UserSegmentActionType.REMOVE
                    )
            );
        }
    }

    private static ApplyPromoResponse getDiscountAmount(ApplyPromoRequest request, PromoCampaign campaign) {
        DiscountRule rule = campaign.getDiscountRule();
        BigDecimal originalFare = request.getOriginalFare();

        BigDecimal minFare = defaultIfNull(rule.getMinFareThreshold(), BigDecimal.ZERO);
        if (originalFare.compareTo(minFare) < 0) {
            throw new BadRequestAlertException(
                    "Original fare is less than the minimum fare threshold",
                    "promoService",
                    "invalidPromoCode"
            );
        }

        BigDecimal discount = calculateDiscount(originalFare, rule);

        if (discount.compareTo(originalFare) > 0) {
            throw new BadRequestAlertException(
                    "Discount amount cannot be greater than original fare",
                    "promoService",
                    "invalidPromoCode"
            );
        }

        return ApplyPromoResponse.builder()
                .campaignPid(campaign.getPid())
                .promoCode(request.getCode())
                .discountAmount(discount)
                .discountRuleDto(rule.toDto())
                .build();
    }

    private static BigDecimal calculateDiscount(BigDecimal originalFare, DiscountRule rule) {
        BigDecimal discountValue = rule.getDiscountValue();
        BigDecimal discount;

        if (rule.getDiscountType() == DiscountType.PERCENTAGE) {
            discount = originalFare
                    .multiply(discountValue)
                    .divide(BigDecimal.valueOf(100), 0, RoundingMode.FLOOR);
        } else {
            discount = discountValue;
        }

        BigDecimal maxCap = rule.getMaxDiscountCap();
        if (maxCap != null) {
            discount = discount.min(maxCap);
        }
        return discount;
    }


    private static BigDecimal defaultIfNull(BigDecimal value, BigDecimal defaultValue) {
        return value != null ? value : defaultValue;
    }

    private boolean validateUserAccountAgeAndTrips(Users user, ValidPromoCampaignProjection campaign) {

        long accountAgeDays = ChronoUnit.DAYS.between(user.getCreatedAt(), Instant.now());
        if (Objects.nonNull(campaign.getMinUserAgeDays()) && accountAgeDays <= campaign.getMinUserAgeDays()) {
            log.error("User {} does not meet the minimum account age requirement for campaign {}", user.getUserId(), campaign.getCampaignId());
            return false;
        }

        if (Objects.nonNull(campaign.getMaxUserLifetimeTrips()) && Objects.nonNull(user.getLifetimeTrips())
                && user.getLifetimeTrips() >= campaign.getMaxUserLifetimeTrips()) {
            log.error("User {} exceeds the maximum lifetime trips limit for campaign {}", user.getUserId(), campaign.getCampaignId());
            return false;
        }
        return true;

    }

    private static ValidatePromoResponse InvalidPromoResponse() {
        return ValidatePromoResponse.builder()
                .isValid(false)
                .build();
    }


    private <T> Page<T> toPage(List<T> list, Pageable pageable) {
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), list.size());

        List<T> content = start >= list.size()
                ? Collections.emptyList()
                : list.subList(start, end);

        return new PageImpl<>(content, pageable, list.size());
    }

//    private String extractPickupZone(GetAvailablePromoReq request) {
//        if (request.getZoneInfo() == null || request.getZoneInfo().getPickup() == null) {
//            return null;
//        }
//        return request.getZoneInfo().getPickup().getZoneCode();
//    }
//
//    private String extractDropoffZone(GetAvailablePromoReq request) {
//        if (request.getZoneInfo() == null || request.getZoneInfo().getDrop() == null) {
//            return null;
//        }
//        return request.getZoneInfo().getDrop().getZoneCode();
//    }

    @Override
    public PromoRedeemResponse redeemPromo(PromoRedeemRequest promoRedeemRequest) {

        String currentUserId = securityUtils.getCurrentUserId();

        Users user = userRepository.findByUserId(currentUserId)
                .orElseThrow(() ->
                        new BadRequestAlertException(
                                "User not found",
                                "promoService",
                                "userNotFound"
                        )
                );

        PromoCampaign promoCampaign = promoCampaignRepository
                .findPromoCampaignByCodeDsl(
                        promoRedeemRequest.getPromoCode(),
                        currentUserId,
                        promoRedeemRequest.getCampaignPid()
                );

        if (promoCampaign == null) {
            throw new BadRequestAlertException(
                    "Promo campaign not found",
                    "promoService",
                    "campaignNotFound"
            );
        }

        String[] targetSegments = promoCampaign.getTargetSegments();

        if (targetSegments == null || targetSegments.length == 0) {
            throw new BadRequestAlertException(
                    "Promo campaign does not have any target segments",
                    "promoService",
                    "invalidCampaign"
            );
        }

        boolean hasDefaultSegment = Arrays.asList(targetSegments).contains("1");

        if (hasDefaultSegment) {
            throw new BadRequestAlertException(
                    "User is not eligible for this promo",
                    "promoService",
                    "segmentMismatch"
            );
        }

        userSegmentManageService.assignOrRemoveUserFromSegments(
                new AssignOrRemoveUserToSegmentRequest(
                        user.getUserId(),
                        List.of(targetSegments),
                        UserSegmentActionType.ASSIGN
                )
        );

        return PromoRedeemResponse.builder()
                .promoCode(promoRedeemRequest.getPromoCode())
                .campaignPid(promoRedeemRequest.getCampaignPid())
                .success(true)
                .build();
    }


    @Override
    public List<AppliedPointsPromoResponse> getAppliedPointsPromoResponse(List<CampaignWithPointsFilterDTO> campaignWithPointsFilterDTOS) {

        return campaignWithPointsFilterDTOS.stream()
                .map(CampaignWithPointsFilterDTO::getPromoCode)
                .distinct()
                .map(promoCodeRepository::findByCode)
                .flatMap(Optional::stream)
                .flatMap(promoCode -> {
                    List<PromoUsage> promoUsages =
                            promoUsageRepository.findAllByPromoCodePid(promoCode.getPid());

                    // Case 1: Promo code applied at least once
                    if (!promoUsages.isEmpty()) {
                        return promoUsages.stream()
                                .filter(promoUsage -> Objects.equals(promoUsage.getUser().getUserId(),
                                        securityUtils.getCurrentUserId())
                                )
                                .map(promoUsage -> AppliedPointsPromoResponse.builder()
                                        .promoCode(promoCode.getCode())
                                        .campaignPid(promoUsage.getCampaign().getPid())
                                        .usedAt(promoUsage.getAppliedAt())
                                        .expiresAt(promoUsage.getCampaign().getEndDate())
                                        .build());
                    }

                    // Case 2: Promo code never applied

                    PromoCampaign campaign = promoCampaignRepository.findCampaignByPromoCode(promoCode.getPid());

                    return Stream.of(
                            AppliedPointsPromoResponse.builder()
                                    .promoCode(promoCode.getCode())
                                    .campaignPid(campaign.getPid())
                                    .usedAt(null)
                                    .expiresAt(campaign.getEndDate())
                                    .build()
                    );
                })
                .toList();
    }
}