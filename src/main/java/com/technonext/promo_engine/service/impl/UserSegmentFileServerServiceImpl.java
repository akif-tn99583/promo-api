package com.technonext.promo_engine.service.impl;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import com.technonext.filemanager.model.FileMetaData;
import com.technonext.filemanager.service.FileManagerService;
import com.technonext.promo_engine.model.dto.response.FileDownloadResponse;
import com.technonext.promo_engine.model.entity.TempUserSegmentMembership;
import com.technonext.promo_engine.repository.TempUserSegmentMembershipRepository;
import com.technonext.promo_engine.repository.UserRepository;
import com.technonext.promo_engine.repository.UserSegmentRepository;
import com.technonext.promo_engine.service.UserSegmentFileServerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Log4j2
@RequiredArgsConstructor
public class UserSegmentFileServerServiceImpl implements UserSegmentFileServerService {

    @Value("${storage.config.bucket-prefix-name}")
    private String bucketPrefixName;

    private final FileManagerService fileManagerService;
    private static final String USER_SEGMENT_DIRECTORY = "/user_segments";
    private static final String USER_SEGMENT_EXTENSIONS = ".csv";
    private static final String USER_SEGMENT_SAMPLE_FILENAME = "user_segment_sample";
    private final TempUserSegmentMembershipRepository tempUserSegmentMembershipRepository;
    private final UserRepository userRepository;
    private final UserSegmentRepository userSegmentRepository;
    private final UserSegmentManageImpl userSegmentManageImpl;

    @Override
    public FileMetaData uploadUserSegmentSampleFile(MultipartFile file) {
        try {
            String path = bucketPrefixName + USER_SEGMENT_DIRECTORY + "/" + USER_SEGMENT_SAMPLE_FILENAME + USER_SEGMENT_EXTENSIONS;
            return fileManagerService.upload(file, path, true);
        } catch (Exception e) {
            log.error("Error uploading file: {}", e.getMessage());
        }
        return null;
    }

    @Override
    public FileDownloadResponse downloadUserSegmentSampleFile() {
        try {
            InputStream inputStream = fileManagerService.downloadFile(bucketPrefixName + USER_SEGMENT_DIRECTORY + "/" + USER_SEGMENT_SAMPLE_FILENAME + USER_SEGMENT_EXTENSIONS);
            String fileName = USER_SEGMENT_SAMPLE_FILENAME + USER_SEGMENT_EXTENSIONS;
            return new FileDownloadResponse(inputStream, fileName);
        } catch (IOException e) {
            log.error("Error downloading file: {}", e.getMessage());
        }
        return null;
    }

    @Override
    public void saveFileToTempDb(MultipartFile file) {
        try {
            processAndSaveFileToDB(file);
            userSegmentManageImpl.saveToOriginalDbFromTemp();
        } catch (IOException e) {
            log.error("Error saving file: {}", e.getMessage());
        }
        log.info("File saved to temp DB");
    }

    private void processAndSaveFileToDB(MultipartFile file) throws IOException {
        try (InputStreamReader reader = new InputStreamReader(file.getInputStream());
             CSVReader csvReader = new CSVReader(reader)) {

            csvReader.skip(1);
            Set<String> uniqueUserSegmentCombination = new HashSet<>();

            String[] line;
            while ((line = csvReader.readNext()) != null) {
                String userId = line[0];
                String segmentIdsStr = line[1];
                List<String> segmentPids = Arrays.stream(segmentIdsStr.split(","))
                        .map(String::trim)
                        .map(pid -> pid.replaceAll("^[\"“”]|[\"“”]$", ""))
                        .toList();

                for (String segmentPid : segmentPids) {

                    String uniqueKey = userId + "_" + segmentPid;

                    if (uniqueUserSegmentCombination.contains(uniqueKey)) {
                        log.info("Skipping duplicate entry for User {} in Segment {}", userId, segmentPid);
                        continue;
                    }

                    uniqueUserSegmentCombination.add(uniqueKey);
                    Optional<TempUserSegmentMembership> existingMembership = tempUserSegmentMembershipRepository
                            .findByUser_UserIdAndSegment_Pid(userId, segmentPid);

                    if (existingMembership.isEmpty()) {
                        TempUserSegmentMembership tempUserSegmentMembership = new TempUserSegmentMembership();
                        tempUserSegmentMembership.setUser(userRepository.findByUserId(userId)
                                .orElseThrow(() -> new ResourceAccessException("User not found")));
                        tempUserSegmentMembership.setSegment(userSegmentRepository.findByPid(segmentPid)
                                .orElseThrow(() -> new ResourceAccessException("Segment not found")));
                        tempUserSegmentMembership.setJoinedAt(LocalDateTime.now());
                        tempUserSegmentMembership.setExpiresAt(LocalDateTime.parse(line[3]));
                        tempUserSegmentMembership.setEvaluatedBy(line[6]);
                        tempUserSegmentMembershipRepository.save(tempUserSegmentMembership);
                    } else {
                        log.info("User {} is already in segment {}", userId, segmentPid);
                    }
                }
            }
        } catch (CsvValidationException e) {
            log.error("Error processing file: {}", e.getMessage());
        }
    }

}
