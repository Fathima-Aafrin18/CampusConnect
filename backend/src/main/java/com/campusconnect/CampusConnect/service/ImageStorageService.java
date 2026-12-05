package com.campusconnect.CampusConnect.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class ImageStorageService {
    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private final Path root;

    public ImageStorageService(@Value("${campusconnect.upload-directory:uploads}") String directory) {
        this.root = Path.of(directory).toAbsolutePath().normalize();
    }

    public String store(String bucket, MultipartFile upload) {
        if (upload == null || upload.isEmpty()) return null;
        if (upload.getSize() > MAX_BYTES) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Image must be 5 MB or smaller");
        String original = upload.getOriginalFilename();
        String extension = original == null || !original.contains(".") ? "" : original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        String mime = upload.getContentType() == null ? "" : upload.getContentType().toLowerCase(Locale.ROOT);
        try {
            byte[] bytes = upload.getBytes();
            String expected = switch (extension) {
                case "jpg", "jpeg" -> "image/jpeg";
                case "png" -> "image/png";
                case "webp" -> "image/webp";
                default -> "";
            };
            if (expected.isEmpty() || !expected.equals(mime) || !matchesSignature(extension, bytes)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Upload must be a valid JPG, PNG, or WEBP image");
            }
            Path folder = root.resolve(bucket).normalize();
            if (!folder.startsWith(root)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid upload location");
            Files.createDirectories(folder);
            String filename = UUID.randomUUID() + "." + (extension.equals("jpeg") ? "jpg" : extension);
            Path destination = folder.resolve(filename).normalize();
            if (!destination.startsWith(folder)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid upload location");
            Files.write(destination, bytes);
            return bucket + "/" + filename;
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save image");
        }
    }

    public Path resolve(String relative) {
        Path path = root.resolve(relative).normalize();
        if (!path.startsWith(root)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found");
        return path;
    }

    public MediaType mediaType(String relative) {
        String lower = relative.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return MediaType.IMAGE_JPEG;
        if (lower.endsWith(".png")) return MediaType.IMAGE_PNG;
        if (lower.endsWith(".webp")) return MediaType.parseMediaType("image/webp");
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found");
    }

    private boolean matchesSignature(String extension, byte[] bytes) {
        if (extension.equals("jpg") || extension.equals("jpeg")) return bytes.length > 3 && (bytes[0] & 255) == 0xff && (bytes[1] & 255) == 0xd8 && (bytes[2] & 255) == 0xff;
        if (extension.equals("png")) return bytes.length >= 8 && (bytes[0] & 255) == 0x89 && bytes[1] == 0x50 && bytes[2] == 0x4e && bytes[3] == 0x47 && bytes[4] == 0x0d && bytes[5] == 0x0a && bytes[6] == 0x1a && bytes[7] == 0x0a;
        return extension.equals("webp") && bytes.length >= 12 && bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F' && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P';
    }
}
