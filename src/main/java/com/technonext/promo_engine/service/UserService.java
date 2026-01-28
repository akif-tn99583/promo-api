package com.technonext.promo_engine.service;

import com.technonext.promo_engine.model.common.PaginatedResponse;
import com.technonext.promo_engine.model.dto.request.SearchUserRequest;
import com.technonext.promo_engine.model.dto.response.UserResponse;
import com.technonext.promo_engine.model.event.UserOnBoardedEvent;

public interface UserService {

    PaginatedResponse<UserResponse> searchUsers(SearchUserRequest request, int page, int size);

    void onBoardUser(UserOnBoardedEvent userOnBoardedEvent);

}
