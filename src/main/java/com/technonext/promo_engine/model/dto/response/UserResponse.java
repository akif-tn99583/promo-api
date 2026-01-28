package com.technonext.promo_engine.model.dto.response;

import com.technonext.promo_engine.model.entity.Users;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserResponse {

    private Long id;
    private String userId;
    private String phone;
    private Integer lifetimeTrips;
    private Boolean isCorporate;

    public UserResponse(Users user) {
        this.id = user.getId();
        this.userId = user.getUserId();
        this.phone = user.getPhone();
        this.lifetimeTrips = user.getLifetimeTrips();
        this.isCorporate = user.getIsCorporate();
    }

}
