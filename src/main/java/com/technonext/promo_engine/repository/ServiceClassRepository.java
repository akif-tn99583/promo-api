package com.technonext.promo_engine.repository;

import com.technonext.promo_engine.model.dto.response.ServiceClassProjection;
import com.technonext.promo_engine.model.entity.ServiceClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceClassRepository extends JpaRepository<ServiceClass, Long>, ServiceClassCustomRepository {

    @Query("SELECT sc.id AS id, sc.normalizedName AS normalizedName FROM ServiceClass sc")
    List<ServiceClassProjection> findAllServiceClasses();
}