package be.kdg.ipj3.platform.backend.common.infrastructure.files.gcs;

import be.kdg.ipj3.platform.backend.common.domain.exception.ServiceUnavailableException;
import be.kdg.ipj3.platform.backend.common.infrastructure.config.GoogleCloudStorageConfig;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import com.google.cloud.storage.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class GCSPublicFileManager implements PublicFileManager {

    private final Storage storage;
    private final GoogleCloudStorageConfig config;
    private static final Logger log = LoggerFactory.getLogger(GCSPublicFileManager.class);

    public GCSPublicFileManager(
            final Storage storage,
            final GoogleCloudStorageConfig config
    ) {
        this.storage = storage;
        this.config = config;
    }

    public String uploadFile(byte[] bytes, String objectPath, String contentType) {
        try {
            BlobInfo blobInfo = BlobInfo.newBuilder(config.getBucketName(), objectPath)
                    .setContentType(contentType)
                    .build();

            Blob blob = storage.create(blobInfo, bytes);
            return objectPath;
        } catch (Exception ex) {
            log.error("Error uploading file to path: {}", objectPath, ex);
            throw new ServiceUnavailableException("Google Cloud Storage", ex);
        }
    }

    public void deleteFile(String fileName) {
        try {
            BlobId blobId = BlobId.of(config.getBucketName(), fileName);
            storage.delete(blobId);
        } catch (Exception ex) {
            log.error("Error deleting file: {}", fileName, ex);
            // Ignore deletion errors, other process cleanup can handle it
        }
    }

    public String getPublicUrl(String objectPath) {
        if (objectPath == null || objectPath.isBlank()) {
            return null;
        }
        if (objectPath.startsWith("http://") || objectPath.startsWith("https://")) {
            return objectPath;
        }
        return String.format("https://storage.googleapis.com/%s/%s", config.getBucketName(), objectPath);
    }
}