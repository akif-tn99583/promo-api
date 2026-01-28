package com.technonext.promo_engine.service.impl;

import com.technonext.filemanager.model.FileMetaData;
import com.technonext.filemanager.service.FileManagerService;
import com.technonext.promo_engine.model.dto.response.FileDownloadResponse;
import com.technonext.promo_engine.model.entity.PromoCampaign;
import com.technonext.promo_engine.model.entity.UserBlacklist;
import com.technonext.promo_engine.model.entity.Users;
import com.technonext.promo_engine.model.enums.BlacklistType;
import com.technonext.promo_engine.repository.PromoCampaignRepository;
import com.technonext.promo_engine.repository.UserBlacklistRepository;
import com.technonext.promo_engine.repository.UserRepository;
import com.technonext.promo_engine.service.BlackListFileServerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Service
@Log4j2
@RequiredArgsConstructor
public class BlackListFileServerServiceImpl implements BlackListFileServerService {

    @Value("${storage.config.bucket-prefix-name}")
    private String bucketPrefixName;

    private final FileManagerService fileManagerService;
    private static final String BLACKLIST_DIRECTORY = "/blacklist";
    private static final String BLACKLIST_EXTENSIONS = ".csv";
    private static final String BLACKLIST_SAMPLE_FILENAME = "blacklist_sample";
    private final UserBlacklistRepository userBlacklistRepository;
    private final UserRepository userRepository;
    private final PromoCampaignRepository promoCampaignRepository;

    @Override
    public FileMetaData uploadBlackListUsersSampleFile(MultipartFile file) {
        try {
            String path = bucketPrefixName+ BLACKLIST_DIRECTORY + "/" + BLACKLIST_SAMPLE_FILENAME + BLACKLIST_EXTENSIONS;
            return fileManagerService.upload(file, path, true);
        } catch (Exception e) {
            log.error("Error uploading file: {}", e.getMessage());
        }
        return null;
    }

    @Override
    public FileDownloadResponse downloadBlackListUsersSampleFile() {
        try {
            InputStream inputStream = fileManagerService.downloadFile(bucketPrefixName + BLACKLIST_DIRECTORY + "/" + BLACKLIST_SAMPLE_FILENAME + BLACKLIST_EXTENSIONS);
            String fileName = BLACKLIST_SAMPLE_FILENAME + BLACKLIST_EXTENSIONS;
            return new FileDownloadResponse(inputStream, fileName);
        } catch (IOException e) {
            log.error("Error downloading file: {}", e.getMessage());
        }
        return null;
    }

    @Override
    public String addBlackListUsers(MultipartFile file) {
        try {
            Set<String> uniqueUserCampaignIds = new HashSet<>();
            BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()));
            String line;

            reader.readLine();

            while ((line = reader.readLine()) != null) {
                String[] columns = line.split(",");
                if (columns.length < 6) continue;

                String userId = columns[0].trim();
                String campaignPid = (columns[1].trim().isEmpty()) ? null
                        : columns[1].trim().replaceAll("^[\"“”]|[\"“”]$", "");
                String reason = columns[2].trim();
                Boolean isActive = Boolean.valueOf(columns[3].trim());
                BlacklistType blacklistType = BlacklistType.valueOf(columns[5].trim().toUpperCase());

                String userCampaignKey = userId + "-" + campaignPid;
                if (uniqueUserCampaignIds.contains(userCampaignKey) || userBlacklistRepository.checkIfUserIsBlacklisted(userId, campaignPid)) {
                    continue;
                }

                uniqueUserCampaignIds.add(userCampaignKey);

                Users user = userRepository.findByUserId(userId)
                        .orElseThrow(() -> new ResourceAccessException("User with ID " + userId + " not found"));

                PromoCampaign campaign = new PromoCampaign();

                if (Objects.nonNull(campaignPid)) {
                    campaign = promoCampaignRepository.findByPid(campaignPid)
                            .orElseThrow(() -> new ResourceAccessException("Promo campaign with ID " + campaignPid + " not found"));
                }

                UserBlacklist userBlacklist = new UserBlacklist();
                userBlacklist.setUser(user);
                userBlacklist.setCampaign(Objects.equals(blacklistType, BlacklistType.GLOBAL) ? null : campaign);
                userBlacklist.setReason(reason);
                userBlacklist.setIsActive(isActive);
                userBlacklist.setExpiresAt(LocalDateTime.parse(columns[4].trim()));
                userBlacklist.setBlacklistType(blacklistType);

                userBlacklistRepository.save(userBlacklist);
            }

            return "File uploaded successfully, and duplicates were skipped!";
        } catch (Exception e) {
            return "Failed to process the file: " + e.getMessage();
        }
    }
}
