package com.technonext.promo_engine.repository;

import com.technonext.promo_engine.model.entity.UserSegment;
import com.technonext.promo_engine.model.entity.Users;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserSegmentCustomRepository {
    List<UserSegment> findUserSegmentsByUserId(String userId);

    Page<Users> findUserDetailsBySegment(String segmentPid, Pageable pageable);
}
