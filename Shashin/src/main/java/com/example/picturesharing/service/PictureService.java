package com.example.picturesharing.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.picturesharing.dto.PhotoResponse;
import com.example.picturesharing.model.Photo;
import com.example.picturesharing.repository.PictureRepository;
import com.example.picturesharing.repository.TagMappingRepository;

//class untuk ngatur proses upload gambar dengan mengecekek deskripsi gambar(max 120 char), trus
//file storage simpen file gambar, pic repo simpen metadata gambar
@Service
public class PictureService {
    private final FileStorageService fileStorageService;
    private final PictureRepository pictureRepository;
    private final TagMappingRepository tagMappingRepository;

    public PictureService(FileStorageService fileStorageService, PictureRepository pictureRepository,
            TagMappingRepository tagMappingRepository) {
        this.fileStorageService = fileStorageService;
        this.pictureRepository = pictureRepository;
        this.tagMappingRepository = tagMappingRepository;
    }

    // dari hasil picture repo, id gambar kemudian di cek
    @Transactional
    public String uploadPicture(int userId, String title, String description, MultipartFile file, List<Integer> tagIds)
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
        Integer idGambar = pictureRepository.savePicture(userId, title, description, storedFileName, file.getSize());

        if (idGambar == null) {
            throw new IllegalStateException("Failed to save picture metadata");
        }

        if (tagIds != null) {
            for (Integer idTag : tagIds) {
                tagMappingRepository.saveMapping(idGambar, idTag);
            }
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

    public int countAllPictures(){
        return pictureRepository.countAllPicture();
    }
}
