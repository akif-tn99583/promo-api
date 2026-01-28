package com.technonext.promo_engine.repository;

import com.technonext.promo_engine.model.entity.UserSegmentMembership;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserSegmentMembershipRepository extends JpaRepository<UserSegmentMembership, Long> {

    Optional<UserSegmentMembership> findByUser_UserIdAndSegmentId(String userId, Long segmentId);
    List<UserSegmentMembership> findByUser_UserId(String userId);

    @Query("SELECT usm.segment.pid FROM UserSegmentMembership usm WHERE usm.user.userId = :userId")
    String[] findUserSegmentIdsByUserId(@Param("userId") String userId);

    List<UserSegmentMembership> findAllByUser_UserId(String userUserId);

    Optional<UserSegmentMembership> findByUser_UserIdAndSegment_Pid(String userId, String segmentPid);
}
