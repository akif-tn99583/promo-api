package com.technonext.promo_engine.repository;

import com.technonext.promo_engine.model.entity.TempUserSegmentMembership;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TempUserSegmentMembershipRepository extends JpaRepository<TempUserSegmentMembership, Long> {
    Optional<TempUserSegmentMembership> findByUser_UserIdAndSegmentId(String userId, Long segmentId);
    Optional<TempUserSegmentMembership> findByUser_UserIdAndSegment_Pid(String userId, String segmentPid);
}
