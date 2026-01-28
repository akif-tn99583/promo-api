package com.technonext.promo_engine.model.dto.request;

import com.technonext.promo_engine.model.enums.UserSegmentActionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AssignOrRemoveUsersToSegmentRequest {
    private List<String> userIds;
    private String segmentPid;
    private UserSegmentActionType action;
}
