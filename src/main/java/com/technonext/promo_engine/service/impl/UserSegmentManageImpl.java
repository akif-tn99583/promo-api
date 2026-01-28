package com.technonext.promo_engine.service.impl;

import com.technonext.promo_engine.model.dto.request.AssignOrRemoveUserToSegmentRequest;
import com.technonext.promo_engine.model.dto.request.AssignOrRemoveUsersToSegmentRequest;
import com.technonext.promo_engine.model.entity.UserSegment;
import com.technonext.promo_engine.model.entity.UserSegmentMembership;
import com.technonext.promo_engine.model.entity.Users;
import com.technonext.promo_engine.model.enums.UserSegmentActionType;
import com.technonext.promo_engine.repository.UserRepository;
import com.technonext.promo_engine.repository.UserSegmentMembershipRepository;
import com.technonext.promo_engine.repository.UserSegmentRepository;
import com.technonext.promo_engine.service.UserSegmentManageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.ResourceAccessException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Service
@Log4j2
@RequiredArgsConstructor
public class UserSegmentManageImpl implements UserSegmentManageService {

    private final UserSegmentMembershipRepository userSegmentMembershipRepository;
    private final UserRepository userRepository;
    private final UserSegmentRepository userSegmentRepository;
    private static final String DEFAULT_USER_SEGMENT_NAME = "Default Segment";
    private final JdbcTemplate jdbcTemplate;

    @Override
    public String assignOrRemoveUserFromSegments(AssignOrRemoveUserToSegmentRequest request) {
        if (Objects.nonNull(request.getAction())) {
            if (Objects.equals(request.getAction(), UserSegmentActionType.ASSIGN)) {
                return assignUserToSegment(request);
            } else {
                return removeUserFromSegment(request);
            }
        }
        return "No Actions were provided";
    }

    public String assignOrRemoveUsersFromSegment(AssignOrRemoveUsersToSegmentRequest request) {
        if (Objects.nonNull(request.getAction())) {
            if (Objects.equals(request.getAction(), UserSegmentActionType.ASSIGN)) {
                return assignUsersToSegment(request);
            } else {
                return removeUsersFromSegment(request);
            }
        }
        return "No Actions were provided";
    }

    private String assignUserToSegment(AssignOrRemoveUserToSegmentRequest request) {

        Users user = userRepository.findByUserId(request.getUserId())
                .orElseThrow(() -> new ResourceAccessException("User not found"));

        for (String segmentPid : request.getSegmentPids()) {
            UserSegment segment = userSegmentRepository.findByPid(segmentPid)
                    .orElseThrow(() -> new ResourceAccessException("Segment not found"));

            Optional<UserSegmentMembership> existingMembership = userSegmentMembershipRepository
                    .findByUser_UserIdAndSegment_Pid(user.getUserId(), segmentPid);

            if (existingMembership.isEmpty()) {
                UserSegmentMembership membership = new UserSegmentMembership();
                membership.setUser(user);
                membership.setSegment(segment);
                membership.setJoinedAt(LocalDateTime.now());

                userSegmentMembershipRepository.save(membership);
            } else {
                log.info("User {} is already assigned to segment {}", user.getUserId(), segmentPid);
            }
        }

        return "Assigned user to segments successfully";
    }

    private String removeUserFromSegment(AssignOrRemoveUserToSegmentRequest request) {

        Users user = userRepository.findByUserId(request.getUserId())
                .orElseThrow(() -> new ResourceAccessException("User not found"));

        for (String segmentPid : request.getSegmentPids()) {
            UserSegmentMembership membership = userSegmentMembershipRepository.findByUser_UserIdAndSegment_Pid(user.getUserId(), segmentPid)
                    .orElseThrow(() -> new ResourceAccessException("User is not assigned to this segment"));

            userSegmentMembershipRepository.delete(membership);
        }

        return "Removed user from segments successfully";

    }

    private String assignUsersToSegment(AssignOrRemoveUsersToSegmentRequest request) {
        UserSegment segment = userSegmentRepository.findByPid(request.getSegmentPid())
                .orElseThrow(() -> new ResourceAccessException("Segment not found"));

        for (String userId : request.getUserIds()) {
            Users user = userRepository.findByUserId(userId)
                    .orElseThrow(() -> new ResourceAccessException("User not found"));

            Optional<UserSegmentMembership> existingMembership = userSegmentMembershipRepository
                    .findByUser_UserIdAndSegment_Pid(user.getUserId(), request.getSegmentPid());

            if (existingMembership.isEmpty()) {
                UserSegmentMembership membership = new UserSegmentMembership();
                membership.setUser(user);
                membership.setSegment(segment);
                membership.setJoinedAt(LocalDateTime.now());

                userSegmentMembershipRepository.save(membership);
            } else {
                log.info("User {} is already assigned to segment {}", user.getUserId(), request.getSegmentPid());
            }
        }

        return "Assigned users to segment successfully";
    }

    private String removeUsersFromSegment(AssignOrRemoveUsersToSegmentRequest request) {
        UserSegment segment = userSegmentRepository.findByPid(request.getSegmentPid())
                .orElseThrow(() -> new ResourceAccessException("Segment not found"));

        for (String userId : request.getUserIds()) {
            Users user = userRepository.findByUserId(userId)
                    .orElseThrow(() -> new ResourceAccessException("User not found"));

            UserSegmentMembership membership = userSegmentMembershipRepository.findByUser_UserIdAndSegment_Pid(user.getUserId(), request.getSegmentPid())
                    .orElseThrow(() -> new ResourceAccessException("User is not assigned to this segment"));

            userSegmentMembershipRepository.delete(membership);
        }

        return "Removed users from segment successfully";
    }

    public void assignOnBoardedUserToSegment(Users user) {
        UserSegment userSegment = userSegmentRepository.findByNameAndIsActiveTrue(DEFAULT_USER_SEGMENT_NAME);
        assignUserToSegment(new AssignOrRemoveUserToSegmentRequest(
                        user.getUserId(),
                        List.of(userSegment.getPid()),
                        UserSegmentActionType.ASSIGN
                )
        );
    }

    @Transactional
    public void saveToOriginalDbFromTemp() {
        CompletableFuture.runAsync(() -> {
            try {
                log.info("Asynchronous task started to move data from temp to original DB.");

                jdbcTemplate.execute("CALL move_to_user_segment_membership()");

                log.info("Data moved from TempUserSegmentMembership to UserSegmentMembership asynchronously.");
            } catch (Exception e) {
                log.error("Error occurred while moving data from TempUserSegmentMembership to UserSegmentMembership", e);
            }
        });
    }
}
