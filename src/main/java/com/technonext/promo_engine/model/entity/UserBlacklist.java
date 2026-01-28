package com.technonext.promo_engine.model.entity;

import com.technonext.promo_engine.model.entity.base.PublicIdEntity;
import com.technonext.promo_engine.model.enums.BlacklistType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_blacklist", indexes = {
        @Index(name = "idx_blacklist_user", columnList = "user_id, isActive"),
        @Index(name = "idx_blacklist_campaign", columnList = "campaign_pid, isActive")
}, schema = "promo")
@Data
@EqualsAndHashCode(callSuper = true)
public class UserBlacklist extends PublicIdEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id",referencedColumnName = "user_id", nullable = false)
    @ToString.Exclude
    private Users user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_pid", referencedColumnName = "pid")
    @ToString.Exclude
    private PromoCampaign campaign;

    @Enumerated(EnumType.STRING)
    @Column(name = "blacklist_type", nullable = false, length = 50)
    private BlacklistType blacklistType;

    @Column(name = "reason", nullable = false, columnDefinition = "TEXT")
    private String reason;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;


}
