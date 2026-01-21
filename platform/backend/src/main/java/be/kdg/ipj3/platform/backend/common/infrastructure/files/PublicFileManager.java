package be.kdg.ipj3.platform.backend.common.infrastructure.files;

public interface PublicFileManager {




    String uploadFile(byte[] fileBytes, String objectPath, String contentType);
    void deleteFile(String fileName);
    String getPublicUrl(String objectPath);
}