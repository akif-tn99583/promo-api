package com.technonext.promo_engine.service.impl;

import com.technonext.promo_engine.model.common.PaginatedResponse;
import com.technonext.promo_engine.model.dto.request.UserSegmentRequest;
import com.technonext.promo_engine.model.dto.response.UserResponse;
import com.technonext.promo_engine.model.dto.response.UserSegmentResponse;
import com.technonext.promo_engine.model.entity.UserSegment;
import com.technonext.promo_engine.model.entity.Users;
import com.technonext.promo_engine.repository.UserSegmentRepository;
import com.technonext.promo_engine.service.UserSegmentService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Log4j2
@RequiredArgsConstructor
public class UserSegmentServiceImpl implements UserSegmentService {

    private final UserSegmentRepository repository;

    @Override
    public List<UserSegmentResponse> getAllUserSegments() {
        return repository.findByIsActiveTrueOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public UserSegmentResponse getUserSegmentById(String pid) {
        UserSegment segment = repository.findByPidAndIsActiveTrue(pid)
                .orElseThrow(() -> new EntityNotFoundException("User segment not found"));
        return toResponse(segment);
    }

    @Override
    public UserSegmentResponse createUserSegment(UserSegmentRequest request) {
        // Add name uniqueness check
        if (repository.existsByNameAndIsActiveTrue(request.getName())) {
            throw new IllegalArgumentException("User segment with this name already exists");
        }

        UserSegment segment = toEntity(request);
        segment = repository.save(segment);
        return toResponse(segment);
    }

    @Override
    public UserSegmentResponse updateUserSegment(String pid, UserSegmentRequest request) {
        UserSegment segment = repository.findByPid(pid)
                .orElseThrow(() -> new EntityNotFoundException("User segment not found"));

        updateEntity(segment, request);
        segment = repository.save(segment);
        return toResponse(segment);
    }

    @Override
    public void deleteUserSegment(String pid) {
        UserSegment segment = repository.findByPidAndIsActiveTrue(pid)
                .orElseThrow(() -> new EntityNotFoundException("User segment not found"));

        segment.setIsActive(false);
        repository.save(segment);
    }

    @Override
    public PaginatedResponse<UserResponse> getSegmentUserDetails(String segmentPid, int page, int size) {

        Page<Users> usersBySegment = repository.findUserDetailsBySegment(segmentPid, PageRequest.of(page, size));

        List<UserResponse> userResponses = usersBySegment.getContent().stream()
                .map(user -> new UserResponse(user))
                .collect(Collectors.toList());

        return PaginatedResponse.from(new PageImpl<>(userResponses, usersBySegment.getPageable(), usersBySegment.getTotalElements()));
    }

    private UserSegment toEntity(UserSegmentRequest request) {
        UserSegment segment = new UserSegment();
        segment.setName(request.getName());
        segment.setDescription(request.getDescription());
        segment.setSegmentType(request.getSegmentType());
        segment.setCriteria(request.getCriteria());
        segment.setIsActive(true);
        return segment;
    }

    private void updateEntity(UserSegment segment, UserSegmentRequest request) {
        segment.setName(request.getName());
        segment.setDescription(request.getDescription());
        segment.setSegmentType(request.getSegmentType());
        segment.setCriteria(request.getCriteria());
        segment.setIsActive(request.getIsActive());
    }

    private UserSegmentResponse toResponse(UserSegment segment) {
        UserSegmentResponse response = new UserSegmentResponse();
        response.setId(segment.getId());
        response.setPid(segment.getPid());
        response.setName(segment.getName());
        response.setDescription(segment.getDescription());
        response.setSegmentType(segment.getSegmentType());
        response.setCriteria(segment.getCriteria());
        response.setIsActive(segment.getIsActive());
        response.setCreatedAt(segment.getCreatedAt());
        response.setCreatedBy(segment.getCreatedBy());
        return response;
    }
}