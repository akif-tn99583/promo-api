package com.technonext.promo_engine.service;

import com.technonext.promo_engine.model.common.PaginatedResponse;
import com.technonext.promo_engine.model.dto.request.UserSegmentRequest;
import com.technonext.promo_engine.model.dto.response.UserResponse;
import com.technonext.promo_engine.model.dto.response.UserSegmentResponse;

import java.util.List;

public interface UserSegmentService {
    List<UserSegmentResponse> getAllUserSegments();
    UserSegmentResponse getUserSegmentById(String pid);
    UserSegmentResponse createUserSegment(UserSegmentRequest request);
    UserSegmentResponse updateUserSegment(String pid, UserSegmentRequest request);
    void deleteUserSegment(String pid);
    PaginatedResponse<UserResponse> getSegmentUserDetails(String segmentPid, int page, int size);
}
