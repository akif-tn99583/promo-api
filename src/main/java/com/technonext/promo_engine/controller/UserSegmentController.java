package com.technonext.promo_engine.controller;

import com.technonext.filemanager.model.FileMetaData;
import com.technonext.promo_engine.model.common.ApiResponse;
import com.technonext.promo_engine.model.common.PaginatedResponse;
import com.technonext.promo_engine.model.dto.request.AssignOrRemoveUserToSegmentRequest;
import com.technonext.promo_engine.model.dto.request.AssignOrRemoveUsersToSegmentRequest;
import com.technonext.promo_engine.model.dto.request.UserSegmentRequest;
import com.technonext.promo_engine.model.dto.response.FileDownloadResponse;
import com.technonext.promo_engine.model.dto.response.UserResponse;
import com.technonext.promo_engine.model.dto.response.UserSegmentResponse;
import com.technonext.promo_engine.service.UserSegmentFileServerService;
import com.technonext.promo_engine.service.UserSegmentManageService;
import com.technonext.promo_engine.service.UserSegmentService;
import com.technonext.promo_engine.util.ApiResponseUtil;
import com.technonext.promo_engine.util.AppRoutes;
import com.technonext.promo_engine.util.MessageConstants;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Log4j2
@RestController
@RequestMapping(AppRoutes.PromoAdminController.USER_SEGMENTS)
@RequiredArgsConstructor
public class UserSegmentController {

    private final UserSegmentService userSegmentService;
    private final UserSegmentManageService userSegmentManageService;
    private final UserSegmentFileServerService fileServerService;

    @Operation(summary = "Get All User Segments", description = "Retrieve all active user segments")
    @GetMapping
    public ResponseEntity<ApiResponse<List<UserSegmentResponse>>> getAllUserSegment() {
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.UserSegment.USER_SEGMENTS_FETCHED,
                        userSegmentService.getAllUserSegments()
                )
        );
    }

    @Operation(summary = "Get User Segment", description = "Retrieve a specific user segment by PID")
    @GetMapping("/{pId}")
    public ResponseEntity<ApiResponse<UserSegmentResponse>> getUserSegmentById(@PathVariable String pId) {
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.UserSegment.USER_SEGMENT_FETCHED,
                        userSegmentService.getUserSegmentById(pId)
                )
        );
    }

    @Operation(summary = "Create User Segment", description = "Create a new user segment")
    @PostMapping
    public ResponseEntity<ApiResponse<UserSegmentResponse>> createUserSegment(@Valid @RequestBody UserSegmentRequest request) {
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.UserSegment.USER_SEGMENT_CREATED,
                        userSegmentService.createUserSegment(request)
                )
        );
    }

    @Operation(summary = "Update User Segment", description = "Update an existing user segment")
    @PutMapping("/{pId}")
    public ResponseEntity<ApiResponse<UserSegmentResponse>> updateUserSegment(@PathVariable String pId,
                                                                              @Valid @RequestBody UserSegmentRequest request) {
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.UserSegment.USER_SEGMENT_UPDATED,
                        userSegmentService.updateUserSegment(pId, request)
                )
        );
    }

    @Operation(summary = "Delete User Segment", description = "Delete a user segment (soft delete)")
    @DeleteMapping("/{pId}")
    public ResponseEntity<ApiResponse<Void>> deleteUserSegment(@PathVariable String pId) {
        userSegmentService.deleteUserSegment(pId);
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.UserSegment.USER_SEGMENT_DELETED,
                        null
                )
        );
    }

    @Operation(summary = "Get Segment User List", description = "Get the list of users in a specific segment")
    @GetMapping("/{pId}/users")
    public ResponseEntity<ApiResponse<PaginatedResponse<UserResponse>>> getSegmentUserDetails(
            @PathVariable String pId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.UserSegment.USER_SEGMENT_USERS_FETCHED,
                        userSegmentService.getSegmentUserDetails(pId, page, size)
                )
        );
    }


    @Operation(
            summary = "Add or Remove User from Segments",
            description = "Adds or removes a user from one or more segments based on the specified action"
    )
    @PostMapping(AppRoutes.PromoAdminController.ASSIGN_REMOVE_USER_TO_MULTIPLE_SEGMENTS)
    public ResponseEntity<ApiResponse<String>> assignOrRemoveUserFromSegments(
            @RequestBody AssignOrRemoveUserToSegmentRequest request) {

        return ResponseEntity.ok(
                ApiResponseUtil.success(MessageConstants.UsersManagementController.MODIFIED_USER_SEGMENTS,
                        userSegmentManageService.assignOrRemoveUserFromSegments(request))
        );
    }

    @Operation(
            summary = "Add or Remove Multiple Users from a Segment",
            description = "Adds or removes multiple users from a segment based on the specified action"
    )
    @PostMapping(AppRoutes.PromoAdminController.ASSIGN_REMOVE_MULTIPLE_USERS_TO_SEGMENT)
    public ResponseEntity<ApiResponse<String>> assignOrRemoveUsersFromSegment(
            @RequestBody AssignOrRemoveUsersToSegmentRequest request) {

        return ResponseEntity.ok(
                ApiResponseUtil.success(MessageConstants.UsersManagementController.MODIFIED_USER_SEGMENTS,
                        userSegmentManageService.assignOrRemoveUsersFromSegment(request))
        );
    }

    @Operation(
            summary = "Upload User Segment File",
            description = "Uploads a file containing user segment data and stores it in MinIO"
    )
    @PostMapping("/upload-sample-file")
    public ResponseEntity<ApiResponse<FileMetaData>> uploadUserSegmentSampleFile(MultipartFile file) {
        FileMetaData fileMetaData = fileServerService.uploadUserSegmentSampleFile(file);

        return ResponseEntity.ok(
                ApiResponseUtil.success(MessageConstants.UsersManagementController.UPLOADED_SAMPLE_SEGMENT_FILE,
                        fileMetaData)
        );
    }

    @Operation(
            summary = "Download Sample User Segment File",
            description = "Downloads the uploaded user segment file from MinIO and auto-triggers the file download"
    )
    @GetMapping("/download-sample-file")
    public ResponseEntity<Resource> downloadUserSegmentFile() {
        FileDownloadResponse fileDownloadResponse = fileServerService.downloadUserSegmentSampleFile();

        InputStreamResource resource = new InputStreamResource(fileDownloadResponse.getInputStream());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(ContentDisposition.attachment().filename(fileDownloadResponse.getFileName()).build());
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

        return ResponseEntity.ok()
                .headers(headers)
                .body(resource);

    }

    @Operation(
            summary = "Upload and Insert User into Segments",
            description = "Uploads a file containing user segment membership data and inserts it into the temp_user_segment_membership table"
    )
    @PostMapping("/upload-user-segments")
    public ResponseEntity<ApiResponse<String>> uploadUserSegmentFile(MultipartFile file) {
        fileServerService.saveFileToTempDb(file);
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.UsersManagementController.UPLOADED_USER_SEGMENTS,
                        null
                )
        );
    }

}