package com.technonext.promo_engine.repository;

import com.technonext.promo_engine.model.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<Users, Long>, UserCustomRepository {

    List<Users> findByPhoneContaining(String phone);

    List<Users> findByIsCorporate(Boolean isCorporate);

    List<Users> findByLifetimeTrips(Integer lifetimeTrips);

    Optional<Users> findByUserId(String userId);
}
