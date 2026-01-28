package com.technonext.promo_engine.repository;

import com.technonext.promo_engine.model.entity.PromoCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PromoCodeRepository extends JpaRepository<PromoCode, Long>, PromoCodeCustomRepository {
    List<PromoCode> findByIsActiveTrueOrderByCreatedAtDesc();
    Optional<PromoCode> findByIdAndIsActiveTrue(Long id);
    Optional<PromoCode> findByCodeAndIsActiveTrue(String code);
    Optional<PromoCode> findByCode(String code);
    boolean existsByCodeAndIsActiveTrue(String code);
    @Modifying
    @Query("UPDATE PromoCode p SET p.currentUses = p.currentUses + 1 WHERE p.id = :promoCodeId")
    void incrementCurrentUses(@Param("promoCodeId") Long promoCodeId);

    boolean existsByIdAndIsActiveTrue(Long promoCodeId);

    boolean existsByPidAndIsActiveTrue(String promoCodePid);
    List<PromoCode> findAllByPidIn(List<String> promoCodePids);

    Optional<PromoCode> findByPidAndIsActiveTrue(String pid);

    Optional<PromoCode> findByPid(String pid);
}