package com.technonext.promo_engine.service;

import com.technonext.promo_engine.model.dto.request.AssignOrRemoveUserToSegmentRequest;
import com.technonext.promo_engine.model.dto.request.AssignOrRemoveUsersToSegmentRequest;

public interface UserSegmentManageService {
    String assignOrRemoveUserFromSegments(AssignOrRemoveUserToSegmentRequest request);
    String assignOrRemoveUsersFromSegment(AssignOrRemoveUsersToSegmentRequest request);
}
