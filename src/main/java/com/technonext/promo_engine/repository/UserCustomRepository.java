package com.technonext.promo_engine.repository;

import com.technonext.promo_engine.model.dto.request.SearchUserRequest;
import com.technonext.promo_engine.model.entity.Users;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserCustomRepository {
    Page<Users> searchUsers(SearchUserRequest request, Pageable pageable);
}
