package com.technonext.promo_engine.service;

import com.technonext.filemanager.model.FileMetaData;
import com.technonext.promo_engine.model.dto.response.FileDownloadResponse;
import org.springframework.web.multipart.MultipartFile;

public interface BlackListFileServerService {
    FileMetaData uploadBlackListUsersSampleFile(MultipartFile file);
    FileDownloadResponse downloadBlackListUsersSampleFile();
    String addBlackListUsers(MultipartFile file);
}
