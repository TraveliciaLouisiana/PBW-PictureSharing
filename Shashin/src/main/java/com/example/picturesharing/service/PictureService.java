package com.example.picturesharing.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.picturesharing.dto.PhotoResponse;
import com.example.picturesharing.model.Photo;
import com.example.picturesharing.repository.PictureRepository;

//class untuk ngatur proses upload gambar dengan mengecekek deskripsi gambar(max 120 char), trus
//file storage simpen file gambar, pic repo simpen metadata gambar
@Service
public class PictureService {
    private final FileStorageService fileStorageService;
    private final PictureRepository pictureRepository;

    public PictureService(FileStorageService fileStorageService, PictureRepository pictureRepository) {
        this.fileStorageService = fileStorageService;
        this.pictureRepository = pictureRepository;
    }

    // nnt user id harus konek ke authnya ali, abis penguna login
    public String uploadPicture(int userId, String title, String description, MultipartFile file)
            throws IOException {
        if (title != null) {
            title = title.trim();
            if (title.length() > 20) {
                throw new IllegalArgumentException("Your title must be maximal 20 characters");
            }
        }
        if (description != null) {
            description = description.trim();

            // handle deskripsi maks 120 karakter
            if (description.length() > 120) {
                throw new IllegalArgumentException("Your description must be maximal 120 characters");
            }
        }

        String storedFileName = fileStorageService.store(file);
        int rows = pictureRepository.savePicture(userId, title, description, storedFileName, file.getSize());

        if (rows != 1) {
            throw new IllegalStateException("Failed to save picture metadata");
        }
        return storedFileName;
    }

    public List<PhotoResponse> getAllPicture() {
        List<Photo> photos = pictureRepository.getAllPicture();
        List<PhotoResponse> responses = new ArrayList<>();
        for (Photo photo : photos) {
            PhotoResponse response = new PhotoResponse();
            response.setId_gambar(photo.getIdGambar());
            response.setJudul(photo.getTitle());
            response.setDeskripsi(photo.getDescription());
            response.setImage_url("/uploads/" + photo.getUrl());
            response.setUploaded_at(photo.getUploadedAt());
            responses.add(response);
        }
        return responses;

    }
}
