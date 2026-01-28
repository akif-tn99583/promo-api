package com.technonext.promo_engine.controller;

import com.technonext.filemanager.model.FileMetaData;
import com.technonext.promo_engine.model.common.ApiResponse;
import com.technonext.promo_engine.model.common.PaginatedResponse;
import com.technonext.promo_engine.model.dto.request.AddBlacklistRequest;
import com.technonext.promo_engine.model.dto.request.ExistBlackListRequest;
import com.technonext.promo_engine.model.dto.request.RemoveUsersFromBlacklistRequest;
import com.technonext.promo_engine.model.dto.response.BlacklistedUserResponse;
import com.technonext.promo_engine.model.dto.response.FileDownloadResponse;
import com.technonext.promo_engine.service.BlackListFileServerService;
import com.technonext.promo_engine.service.UserBlacklistService;
import com.technonext.promo_engine.util.ApiResponseUtil;
import com.technonext.promo_engine.util.AppRoutes;
import com.technonext.promo_engine.util.MessageConstants;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Log4j2
@RestController
@RequestMapping(AppRoutes.PromoAdminController.BLACKLIST_USERS)
@RequiredArgsConstructor
public class BlackListUserController {
    private final UserBlacklistService userBlacklistService;
    private final BlackListFileServerService blackListFileServerService;

    @Operation(
            summary = "Fetch Blacklisted Users",
            description = "Fetches all the blacklisted users"
    )
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<PaginatedResponse<BlacklistedUserResponse>>> getBlacklistedUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        Pageable pageable = PageRequest.of(page, size);

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.BlackListUserController.BLACKLIST_USERS,
                        userBlacklistService.getBlacklistedUsers(pageable)
                )
        );
    }

    @Operation(
            summary = "Add Users to Blacklist",
            description = "Adds multiple users to the blacklist for a specified campaign with reasons and optional expiration dates"
    )
    @PostMapping("/users")
    public ResponseEntity<ApiResponse<List<BlacklistedUserResponse>>> addToBlacklist(
            @RequestBody List<AddBlacklistRequest> requestList
    ) {
        List<BlacklistedUserResponse> blacklistedUsers = userBlacklistService.addUsersToBlacklist(requestList);

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.BlackListUserController.USER_BLACKLISTED,
                        blacklistedUsers
                )
        );
    }

    @Operation(
            summary = "Remove Users from Blacklist",
            description = "Removes multiple users from the blacklist based on the provided blacklist IDs"
    )
    @DeleteMapping("/users")
    public ResponseEntity<ApiResponse<List<BlacklistedUserResponse>>> removeUsersFromBlacklist(
            @RequestBody RemoveUsersFromBlacklistRequest request
    ) {
        List<BlacklistedUserResponse> removedUsers = userBlacklistService.removeUsersFromBlacklist(request);

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.BlackListUserController.USER_REMOVED_FROM_BLACKLIST,
                        removedUsers
                )
        );
    }

    @Operation(
            summary = "Check if User is Blacklisted",
            description = "Checks whether the user is blacklisted based on userId"
    )
    @PostMapping("/exists")
    public ResponseEntity<ApiResponse<Boolean>> checkIfUserIsBlacklisted(@RequestBody ExistBlackListRequest existBlackListRequest) {
        boolean isBlacklisted = userBlacklistService.isUserBlacklistedByCampaignId(existBlackListRequest);

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.BlackListUserController.BLACKLIST_STATUS,
                        isBlacklisted
                )
        );
    }

    @Operation(
            summary = "Upload Blacklist Sample File",
            description = "Uploads a file containing sample blacklist file and stores it in MinIO"
    )
    @PostMapping("/upload-sample-file")
    public ResponseEntity<ApiResponse<FileMetaData>> uploadBlackListUsersSampleFile(MultipartFile file) {
        FileMetaData fileMetaData = blackListFileServerService.uploadBlackListUsersSampleFile(file);

        return ResponseEntity.ok(
                ApiResponseUtil.success(MessageConstants.BlackListUserController.UPLOADED_SAMPLE_BLACKLIST_FILE,
                        fileMetaData)
        );
    }

    @Operation(
            summary = "Download Blacklist Sample File",
            description = "Downloads the uploaded sample blacklist file from MinIO and auto-triggers the file download"
    )
    @GetMapping("/download-sample-file")
    public ResponseEntity<Resource> downloadBlackListUsersSampleFile() {
        FileDownloadResponse fileDownloadResponse = blackListFileServerService.downloadBlackListUsersSampleFile();

        InputStreamResource resource = new InputStreamResource(fileDownloadResponse.getInputStream());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(ContentDisposition.attachment().filename(fileDownloadResponse.getFileName()).build());
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

        return ResponseEntity.ok()
                .headers(headers)
                .body(resource);

    }

    @Operation(
            summary = "Upload and Insert User into Blacklist",
            description = "Upload and Insert User into Blacklist"
    )
    @PostMapping("/upload-users")
    public ResponseEntity<ApiResponse<String>> uploadUserSegmentFile(MultipartFile file) {
        blackListFileServerService.addBlackListUsers(file);
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.BlackListUserController.UPLOADED_BLACKLIST_FILE,
                        null
                )
        );
    }
}
