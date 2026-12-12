package com.example.picturesharing.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

//class untuk menyimpan file gambar(fisik) yg di upload user ke lokal storage
@Service
public class FileStorageService {
    private final Path uploadPath;

    public FileStorageService(
            @Value("${app.upload.dir}") String uploadDir) {
        this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
    }
    
    //cek file yg diterima, cek extensionnya apa, bikin uuid, trus disimpen
    public String store(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }
        String extension = getExtension(file.getContentType());

        if (extension == null) {
            throw new IllegalArgumentException("Unsupported file format");
        }

        Files.createDirectories(uploadPath);

        String storedFilename = UUID.randomUUID().toString() + extension;
        Path destination = uploadPath.resolve(storedFilename).normalize();

        if (!destination.startsWith(uploadPath)) {
            throw new IOException("Invalid file location");
        }
        Files.copy(file.getInputStream(), destination);
        return storedFilename;
    }

    public void delete(String storedFilename) throws IOException {
        if (storedFilename == null || storedFilename.isBlank()) {
            return;
        }
        Path file = uploadPath.resolve(storedFilename).normalize();
        if (!file.startsWith(uploadPath)) {
            throw new IOException("Invalid file location");
        }
        Files.deleteIfExists(file);
    }

    //nentuin jenis extension filenya apa base on content type
    private String getExtension(String contentType) {
        if (contentType == null)
            return null;

        return switch (contentType) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/gif" -> ".gif";
            default -> null;
        };
    }
}
