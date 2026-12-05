package com.campusconnect.CampusConnect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

class ImageStorageServiceTest {
    @TempDir
    Path directory;

    @Test
    void storesImageWithGeneratedFilenameAndExpectedSignature() throws Exception {
        ImageStorageService storage = new ImageStorageService(directory.toString());
        byte[] jpeg = {(byte) 0xff, (byte) 0xd8, (byte) 0xff, 0x00};
        MockMultipartFile upload = new MockMultipartFile("photo", "campus-photo.jpg", "image/jpeg", jpeg);

        String relativePath = storage.store("lost-items", upload);

        assertTrue(relativePath.matches("lost-items/[0-9a-f-]{36}\\.jpg"));
        assertArrayEquals(jpeg, Files.readAllBytes(storage.resolve(relativePath)));
    }

    @Test
    void rejectsMismatchedExtensionAndMimeType() {
        ImageStorageService storage = new ImageStorageService(directory.toString());
        MockMultipartFile upload = new MockMultipartFile("photo", "image.png", "image/jpeg",
                new byte[] {(byte) 0xff, (byte) 0xd8, (byte) 0xff, 0x00});

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> storage.store("lost-items", upload));

        assertEquals(400, error.getStatusCode().value());
        assertFalse(Files.exists(directory.resolve("lost-items")));
    }

    @Test
    void rejectsUploadPathTraversal() {
        ImageStorageService storage = new ImageStorageService(directory.toString());
        MockMultipartFile upload = new MockMultipartFile("photo", "image.jpg", "image/jpeg",
                new byte[] {(byte) 0xff, (byte) 0xd8, (byte) 0xff, 0x00});

        assertThrows(ResponseStatusException.class, () -> storage.store("../outside", upload));
    }

    private static void assertArrayEquals(byte[] expected, byte[] actual) {
        org.junit.jupiter.api.Assertions.assertArrayEquals(expected, actual);
    }
}
