package com.technonext.promo_engine.repository;

import com.technonext.promo_engine.model.entity.UserBlacklist;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserBlacklistRepository extends JpaRepository<UserBlacklist, Long>, UserBlacklistCustomRepository{
    boolean existsByUser_UserId(String userId);

    boolean existsByUser_UserIdAndCampaignId(String userId, Long campaignId);

    boolean existsByUser_UserIdAndCampaignIdIsNull(String userId);

    @Query("SELECT ub.campaign.pid FROM UserBlacklist ub WHERE ub.user.userId = :userId " +
            "AND ub.expiresAt is null OR ub.expiresAt > :currentDateTime")
    List<String> findCampaignIdsByUserId(@Param("userId") String userId, @Param("currentDateTime") LocalDateTime currentDateTime);

    void deleteAllByUser_UserId(@NotNull String userId);

    Optional<UserBlacklist> findByPid(String pid);

    @Modifying
    @Query("DELETE FROM UserBlacklist ub WHERE ub.expiresAt is not null AND ub.expiresAt < :currentDateTime")
    int deleteAllExpired(@Param("currentDateTime") LocalDateTime currentDateTime);
}
