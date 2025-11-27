package be.kdg.ipj3.platform.backend.common.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GoogleCloudStorageConfig {

    @Value("${gcs.bucket-name}")
    private String bucketName;

    public String getBucketName() {
        return bucketName;
    }
}
