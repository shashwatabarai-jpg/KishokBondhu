package com.krishokbondhu.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/** ছবি সংরক্ষণ। শুধু JPG / PNG / WEBP নেওয়া হয় এবং ফাইলের আসল ভেতরের বাইট দেখে যাচাই করা হয়। */
@Service
public class FileStorageService {
    private final Path root;

    public FileStorageService(@Value("${app.upload-dir:uploads}") String dir) throws IOException {
        this.root = Paths.get(dir).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    public Path getRoot() {
        return root;
    }

    /** ফাইল না থাকলে null। ছবি ঠিক না হলে IllegalArgumentException। */
    public String saveImage(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }
        byte[] head;
        try (InputStream in = file.getInputStream()) {
            head = in.readNBytes(12);
        }
        String ext = detectExtension(head);
        if (ext == null) {
            throw new IllegalArgumentException("unsupported image");
        }
        String name = UUID.randomUUID() + ext;
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, root.resolve(name));
        }
        return name;
    }

    public void delete(String filename) {
        if (filename == null || !filename.matches("[a-f0-9\\-]{36}\\.(jpg|png|webp)")) {
            return;
        }
        try {
            Files.deleteIfExists(root.resolve(filename));
        } catch (IOException ignored) {
            // ফাইল মুছতে না পারলে সমস্যা নেই
        }
    }

    private static String detectExtension(byte[] h) {
        if (h.length >= 3 && (h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF) {
            return ".jpg";
        }
        if (h.length >= 8 && (h[0] & 0xFF) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G') {
            return ".png";
        }
        if (h.length >= 12 && h[0] == 'R' && h[1] == 'I' && h[2] == 'F' && h[3] == 'F'
                && h[8] == 'W' && h[9] == 'E' && h[10] == 'B' && h[11] == 'P') {
            return ".webp";
        }
        return null;
    }
}
