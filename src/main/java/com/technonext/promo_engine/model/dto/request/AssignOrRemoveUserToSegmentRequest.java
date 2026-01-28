package com.technonext.promo_engine.model.dto.request;

import com.technonext.promo_engine.model.enums.UserSegmentActionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AssignOrRemoveUserToSegmentRequest {
    private String userId;
    private List<String> segmentPids;
    private UserSegmentActionType action;
}
