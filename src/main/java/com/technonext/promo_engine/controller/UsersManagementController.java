package com.technonext.promo_engine.controller;

import com.technonext.promo_engine.model.common.ApiResponse;
import com.technonext.promo_engine.model.common.PaginatedResponse;
import com.technonext.promo_engine.model.dto.request.SearchUserRequest;
import com.technonext.promo_engine.model.dto.response.UserResponse;
import com.technonext.promo_engine.service.UserService;
import com.technonext.promo_engine.util.ApiResponseUtil;
import com.technonext.promo_engine.util.AppRoutes;
import com.technonext.promo_engine.util.MessageConstants;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Log4j2
@RestController
@RequestMapping(AppRoutes.PromoAdminController.USERS_MANAGEMENT)
@RequiredArgsConstructor
public class UsersManagementController {

    private final UserService userService;

    @Operation(
            summary = "Search Users",
            description = "Searches users based on provided filters such as phone, corporate status, or lifetime trips"
    )
    @GetMapping("/search-users")
    public ResponseEntity<ApiResponse<PaginatedResponse<UserResponse>>> searchUsers(
            @Valid SearchUserRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.UsersManagementController.SEARCHED_USERS,
                        userService.searchUsers(request, page, size)
                )
        );
    }


}
