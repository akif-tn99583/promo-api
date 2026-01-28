package com.technonext.promo_engine.model.entity;

import com.technonext.promo_engine.model.entity.base.PublicIdEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_users_phone", columnList = "phone"),
        @Index(name = "idx_users_lifetime_trips", columnList = "lifetimeTrips"),
        @Index(name = "idx_users_last_trip_date", columnList = "lastTripDate")
}, schema = "promo")
@Data
@EqualsAndHashCode(callSuper = true)
public class Users extends PublicIdEntity {

    @Column(name = "user_id", unique = true, nullable = false)
    private String userId;

    @Column(name = "phone", nullable = false, unique = true, length = 20)
    private String phone;

    @Column(name = "lifetime_trips", nullable = false)
    private Integer lifetimeTrips = 0;

    @Column(name = "last_trip_date")
    private LocalDateTime lastTripDate;

    @Column(name = "is_corporate", nullable = false)
    private Boolean isCorporate = false;
}
