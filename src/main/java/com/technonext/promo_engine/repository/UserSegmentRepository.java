package com.technonext.promo_engine.repository;

import com.technonext.promo_engine.model.entity.UserSegment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserSegmentRepository extends JpaRepository<UserSegment, Long>, UserSegmentCustomRepository {
    List<UserSegment> findByIsActiveTrueOrderByCreatedAtDesc();
    Optional<UserSegment> findByIdAndIsActiveTrue(Long id);
    boolean existsByNameAndIsActiveTrue(String name);
    UserSegment findByNameAndIsActiveTrue(String name);
    boolean existsByPid(String segmentPid);

    Optional<UserSegment> findByPidAndIsActiveTrue(String pid);
    Optional<UserSegment> findByPid(String pid);
}
