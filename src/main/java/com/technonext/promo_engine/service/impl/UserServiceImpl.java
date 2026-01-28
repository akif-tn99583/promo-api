package com.technonext.promo_engine.service.impl;

import com.technonext.promo_engine.model.common.PaginatedResponse;
import com.technonext.promo_engine.model.dto.request.SearchUserRequest;
import com.technonext.promo_engine.model.dto.response.UserResponse;
import com.technonext.promo_engine.model.entity.Users;
import com.technonext.promo_engine.model.event.UserOnBoardedEvent;
import com.technonext.promo_engine.repository.UserRepository;
import com.technonext.promo_engine.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@Log4j2
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository usersRepository;
    private final UserSegmentManageImpl userSegmentManageImpl;

    @Override
    public PaginatedResponse<UserResponse> searchUsers(SearchUserRequest request, int page, int size) {

        Page<Users> users = usersRepository.searchUsers(request, PageRequest.of(page, size));

        if (users.isEmpty()) {
            log.info("No users found with the given criteria: {}", request);
        }

        return PaginatedResponse.from(users.map(UserResponse::new));
    }

    @Override
    public void onBoardUser(UserOnBoardedEvent userOnBoardedEvent) {
        Users user = new Users();
        user.setUserId(userOnBoardedEvent.getUserId());
        user.setPhone(userOnBoardedEvent.getPhone());
        user.setLifetimeTrips(userOnBoardedEvent.getLifetimeTrips() != null ? userOnBoardedEvent.getLifetimeTrips() : 0);
        user.setLastTripDate(userOnBoardedEvent.getLastTripDate());
        user.setIsCorporate(userOnBoardedEvent.getIsCorporate() != null ? userOnBoardedEvent.getIsCorporate() : false);
        usersRepository.save(user);
        userSegmentManageImpl.assignOnBoardedUserToSegment(user);
    }
}
