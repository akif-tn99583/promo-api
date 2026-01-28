package com.technonext.promo_engine.model.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class RemoveUsersFromBlacklistRequest {
    private List<String> blackListPids;
}
