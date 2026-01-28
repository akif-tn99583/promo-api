package com.technonext.promo_engine.repository;

public interface UserBlacklistCustomRepository {
    boolean checkIfUserIsBlacklisted(String userId, String campaignPid);
}
