package com.technonext.promo_engine.config.storageConfig;

import com.technonext.filemanager.model.ServiceName;
import com.technonext.promo_engine.model.enums.FileType;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "storage.config")
@Data
public class StorageFileConfigProperties {
    private String url;
    private String accessKey;
    private String secretKey;
    private String bucketName;
    private long maxFileSize;
    private ServiceName serviceName;
    private List<String> allowedExtensions = FileType.getAllMimeTypes();
    private String region;

}
