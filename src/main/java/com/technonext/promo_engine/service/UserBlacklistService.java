package com.technonext.promo_engine.service;

import com.technonext.promo_engine.model.common.PaginatedResponse;
import com.technonext.promo_engine.model.dto.request.AddBlacklistRequest;
import com.technonext.promo_engine.model.dto.request.ExistBlackListRequest;
import com.technonext.promo_engine.model.dto.request.RemoveUsersFromBlacklistRequest;
import com.technonext.promo_engine.model.dto.response.BlacklistedUserResponse;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface UserBlacklistService {
    PaginatedResponse<BlacklistedUserResponse> getBlacklistedUsers(Pageable pageable);

    List<BlacklistedUserResponse> addUsersToBlacklist(List<AddBlacklistRequest> requestList);

    List<BlacklistedUserResponse> removeUsersFromBlacklist(RemoveUsersFromBlacklistRequest request);

    boolean isUserBlacklisted(String userId);

    boolean isUserBlacklistedByCampaignId(ExistBlackListRequest existBlackListRequest);

    boolean isUserGloballyBlacklisted(String userId);

    List<String> getBlacklistedCampaignIds(String userId, LocalDateTime currentDateTime);

    void performBlacklistCleanup();
}

