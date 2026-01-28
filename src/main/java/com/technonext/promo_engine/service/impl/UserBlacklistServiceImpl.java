package com.technonext.promo_engine.service.impl;

import com.technonext.promo_engine.model.common.PaginatedResponse;
import com.technonext.promo_engine.model.dto.request.AddBlacklistRequest;
import com.technonext.promo_engine.model.dto.request.ExistBlackListRequest;
import com.technonext.promo_engine.model.dto.request.RemoveUsersFromBlacklistRequest;
import com.technonext.promo_engine.model.dto.response.BlacklistedUserResponse;
import com.technonext.promo_engine.model.entity.PromoCampaign;
import com.technonext.promo_engine.model.entity.UserBlacklist;
import com.technonext.promo_engine.model.entity.Users;
import com.technonext.promo_engine.model.enums.BlacklistType;
import com.technonext.promo_engine.repository.PromoCampaignRepository;
import com.technonext.promo_engine.repository.UserBlacklistRepository;
import com.technonext.promo_engine.repository.UserRepository;
import com.technonext.promo_engine.service.UserBlacklistService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.ResourceAccessException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Log4j2
@RequiredArgsConstructor
public class UserBlacklistServiceImpl implements UserBlacklistService {

    private final UserBlacklistRepository userBlacklistRepository;
    private final UserRepository userRepository;
    private final PromoCampaignRepository promoCampaignRepository;

    @Override
    public PaginatedResponse<BlacklistedUserResponse> getBlacklistedUsers(Pageable pageable) {

        Page<UserBlacklist> userBlacklists = userBlacklistRepository.findAll(pageable);

        return PaginatedResponse.from(userBlacklists.map(BlacklistedUserResponse::new));
    }

    @Override
    @Transactional
    public List<BlacklistedUserResponse> addUsersToBlacklist(List<AddBlacklistRequest> requestList) {

        List<UserBlacklist> blacklistedUsers = new ArrayList<>();

        for (AddBlacklistRequest request : requestList) {
            Users user = userRepository.findByUserId(request.getUserId())
                    .orElseThrow(() -> new ResourceAccessException("User with ID " + request.getUserId() + " not found"));

            PromoCampaign campaign = new PromoCampaign();
            if (Objects.nonNull(request.getCampaignPid())) {
                campaign = promoCampaignRepository.findByPid(request.getCampaignPid())
                        .orElseThrow(() -> new ResourceAccessException("Promo campaign with ID " + request.getCampaignPid() + " not found"));
            }

            boolean isBlacklisted
                    = userBlacklistRepository.checkIfUserIsBlacklisted(request.getUserId(), request.getCampaignPid());

            if (isBlacklisted) continue;

            if (Objects.isNull(request.getCampaignPid())) {
                userBlacklistRepository.deleteAllByUser_UserId(request.getUserId());
            }

            UserBlacklist blacklist = new UserBlacklist();
            blacklist.setUser(user);
            blacklist.setCampaign(Objects.equals(request.getBlacklistType(), BlacklistType.GLOBAL) ? null : campaign);
            blacklist.setReason(request.getReason());
            blacklist.setIsActive(request.getIsActive());
            blacklist.setExpiresAt(request.getExpiresAt());
            blacklist.setBlacklistType(request.getBlacklistType());

            userBlacklistRepository.save(blacklist);

            blacklistedUsers.add(blacklist);
        }

        return blacklistedUsers.stream()
                .map(BlacklistedUserResponse::new)
                .toList();
    }

    @Override
    public List<BlacklistedUserResponse> removeUsersFromBlacklist(RemoveUsersFromBlacklistRequest request) {

        List<UserBlacklist> blacklistedUsersToRemove = new ArrayList<>();
        for (String pid : request.getBlackListPids()) {
            UserBlacklist blacklist = userBlacklistRepository.findByPid(pid)
                    .orElseThrow(() -> new ResourceAccessException("Blacklist entry not found for ID " + pid));

            blacklistedUsersToRemove.add(blacklist);

            userBlacklistRepository.delete(blacklist);
        }

        return blacklistedUsersToRemove.stream()
                .map(BlacklistedUserResponse::new)
                .collect(Collectors.toList());
    }

    @Override
    public boolean isUserBlacklisted(String userId) {
        return userBlacklistRepository.existsByUser_UserId(userId);
    }

    @Override
    public boolean isUserBlacklistedByCampaignId(ExistBlackListRequest existBlackListRequest) {
        return userBlacklistRepository.checkIfUserIsBlacklisted(existBlackListRequest.getUserId(),
                existBlackListRequest.getCampaignPid());
    }

    @Override
    public boolean isUserGloballyBlacklisted(String userId) {
        return userBlacklistRepository.existsByUser_UserIdAndCampaignIdIsNull(userId);
    }

    //Todo: apply blacklist rules
    @Override
    public List<String> getBlacklistedCampaignIds(String userId, LocalDateTime currentDateTime) {
        return userBlacklistRepository.findCampaignIdsByUserId(userId, currentDateTime);
    }

    @Override
    @Transactional
    public void performBlacklistCleanup() {
        int deleted = userBlacklistRepository.deleteAllExpired(LocalDateTime.now());
        log.info("Deleted {} expired blacklist entries.", deleted);
    }
}
