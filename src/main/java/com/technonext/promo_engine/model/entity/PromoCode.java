package com.technonext.promo_engine.model.entity;

import com.technonext.promo_engine.model.entity.base.PublicIdEntity;
import com.technonext.promo_engine.model.enums.CodeType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@Table(name = "promo_codes", indexes = {
        @Index(name = "idx_promo_codes_lookup", columnList = "code, isActive"),
        @Index(name = "idx_promo_codes_user_specific", columnList = "userSpecificId")
}, schema = "promo")
@Data
@EqualsAndHashCode(callSuper = true)
public class PromoCode extends PublicIdEntity {

    @Column(name = "code", nullable = false, length = 50, unique = true)
    private String code;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "is_single_use", nullable = false)
    private Boolean isSingleUse = false;

    @Column(name = "is_user_specific", nullable = false)
    private Boolean isUserSpecific = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_specific_id", referencedColumnName = "user_id")
    @ToString.Exclude
    private Users userSpecific;

    @Enumerated(EnumType.STRING)
    @Column(name = "code_type", length = 20)
    private CodeType codeType = CodeType.MANUAL;

    @Column(name = "max_use", nullable = false)
    private Integer maxUse = 0;

    @Column(name = "current_uses", nullable = false)
    private Integer currentUses = 0;

    @Column(name = "first_used_at")
    private LocalDateTime firstUsedAt;

    @Column(name = "last_used_at")
    private LocalDateTime lastUsedAt;


}
