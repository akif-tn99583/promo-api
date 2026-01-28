package com.technonext.promo_engine.model.dto.response;

import com.technonext.promo_engine.model.entity.UserSegmentMembership;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;


@Getter
@Setter
public class UserSegmentMembershipResponse {

    private String userId;
    private Long segmentId;
    private LocalDateTime joinedAt;

    public UserSegmentMembershipResponse(UserSegmentMembership membership) {
        this.userId = membership.getUser().getUserId();
        this.segmentId = membership.getSegment().getId();
        this.joinedAt = membership.getJoinedAt();
    }

}
