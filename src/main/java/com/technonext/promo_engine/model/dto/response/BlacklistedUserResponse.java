package com.technonext.promo_engine.model.dto.response;

import com.technonext.promo_engine.model.entity.UserBlacklist;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
public class BlacklistedUserResponse {
    private Long id;
    private String pid;
    private String userId;
    private String userPhone;
    private Long campaignId;
    private String reason;
    private Boolean isActive;
    private LocalDateTime expiresAt;

    public BlacklistedUserResponse(UserBlacklist userBlacklist) {
        this.id = userBlacklist.getId();
        this.pid = userBlacklist.getPid();
        this.userId = userBlacklist.getUser().getUserId();
        this.userPhone = userBlacklist.getUser().getPhone();
        this.campaignId = userBlacklist.getCampaign() != null ? userBlacklist.getCampaign().getId() : null;
        this.reason = userBlacklist.getReason();
        this.isActive = userBlacklist.getIsActive();
        this.expiresAt = userBlacklist.getExpiresAt();
    }
}
