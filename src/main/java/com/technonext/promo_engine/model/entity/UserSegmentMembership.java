package com.technonext.promo_engine.model.entity;

import com.technonext.promo_engine.model.entity.base.PublicIdEntity;
import com.technonext.promo_engine.model.enums.MembershipSource;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_segment_memberships",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "segment_pid"}),
        indexes = {
                @Index(name = "idx_membership_user", columnList = "user_id"),
                @Index(name = "idx_membership_segment", columnList = "segment_pid")
        }
        , schema = "promo")
@Data
@EqualsAndHashCode(callSuper = true)
public class UserSegmentMembership extends PublicIdEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "user_id", nullable = false)
    @ToString.Exclude
    private Users user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "segment_pid", nullable = false, referencedColumnName = "pid")
    @ToString.Exclude
    private UserSegment segment;

    @Column(name = "joined_at", nullable = false)
    private LocalDateTime joinedAt = LocalDateTime.now();

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "last_evaluated_at", nullable = false)
    private LocalDateTime lastEvaluatedAt = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(name = "source", length = 20)
    private MembershipSource source = MembershipSource.AUTOMATIC;

    @Column(name = "evaluated_by", length = 50)
    private String evaluatedBy;


}
