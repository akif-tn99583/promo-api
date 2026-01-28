package com.technonext.promo_engine.repository;

import com.technonext.promo_engine.model.entity.DiscountRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DiscountRuleRepository extends JpaRepository<DiscountRule, Long> {
    List<DiscountRule> findByIsActiveTrueOrderByCreatedAtDesc();
    Optional<DiscountRule> findByIdAndIsActiveTrue(Long id);

    Optional<DiscountRule> findByPidAndIsActiveTrue(String pId);
    Optional<DiscountRule> findByPid(String pId);
}
