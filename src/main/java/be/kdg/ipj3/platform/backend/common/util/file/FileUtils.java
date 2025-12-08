package be.kdg.ipj3.platform.backend.common.util.file;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLConnection;

public class FileUtils {

    public static String detectContentType(byte[] fileBytes) throws IOException {
        try (ByteArrayInputStream is = new ByteArrayInputStream(fileBytes)) {
            String contentType = URLConnection.guessContentTypeFromStream(is);
            if (contentType == null) {
                throw new IllegalArgumentException("Could not detect file type");
            }
            return contentType;
        }
    }

    public static String extensionFromMimeType(String mimeType) {
        return switch (mimeType) {
            case "image/png" -> ".png";
            case "image/jpeg" -> ".jpg";
            case "image/webp" -> ".webp";
            default -> throw new IllegalArgumentException("Unsupported file type: " + mimeType);
        };
    }
}