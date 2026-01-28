package com.technonext.promo_engine.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserPromoListRes {
//    private String userId;
    private List<UserServiceWiseRule> userServiceWiseRules;
//    private String message;
}