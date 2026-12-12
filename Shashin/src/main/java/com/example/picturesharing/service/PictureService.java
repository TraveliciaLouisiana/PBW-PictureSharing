package com.example.picturesharing.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.example.picturesharing.dto.PhotoResponse;
import com.example.picturesharing.model.Picture;
import com.example.picturesharing.repository.PictureRepository;
import com.example.picturesharing.repository.TagMappingRepository;
import com.example.picturesharing.dto.PhotoPageResponse;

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
        List<Picture> photos = pictureRepository.getAllPicture();
        List<PhotoResponse> responses = new ArrayList<>();

        for (Picture picture : photos) {
            PhotoResponse response = new PhotoResponse();
            response.setId_gambar(picture.getIdGambar());
            response.setJudul(picture.getTitle());
            response.setDeskripsi(picture.getDescription());
            response.setImage_url("/uploads/" + picture.getUrl());
            response.setUploaded_at(picture.getUploadedAt());
            responses.add(response);
        }

        return responses;
    }

    public Picture getPictureDetail(int id_gambar) {
        try {
            return pictureRepository.getDetailPictureByIdgambar(id_gambar);
        } catch (EmptyResultDataAccessException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Foto tidak ditemukan", e);
        }
    }

    public List<PhotoResponse> getAllPicturesByUserID(int id_user) {
        List<Picture> photos = pictureRepository.getAllPictureByUserId(id_user);
        List<PhotoResponse> responses = new ArrayList<>();
        for (Picture picture : photos) {
            PhotoResponse photoResponse = new PhotoResponse();
            photoResponse.setJudul(picture.getTitle());
            photoResponse.setId_gambar(picture.getIdGambar());
            photoResponse.setDeskripsi(picture.getDescription());
            photoResponse.setUploaded_at(picture.getUploadedAt());
            photoResponse.setImage_url("/uploads/" + picture.getUrl());
            photoResponse.setTags(picture.getTags());
            responses.add(photoResponse);
        }
        return responses;
    }

    public Picture getPictureDetailByUserId(int idUser, int id_gambar) {
        try {
            return pictureRepository.getPictureDetailByUserId(idUser, id_gambar);
        } catch (EmptyResultDataAccessException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Foto tidak ditemukan", e);
        }
    }

    public List<PhotoResponse> getAllPictureByTags(int idTag) {
        List<Picture> photos = pictureRepository.getAllPictureByTag(idTag);
        List<PhotoResponse> responses = new ArrayList<>();
        for (Picture picture : photos) {
            PhotoResponse photoResponse = new PhotoResponse();
            photoResponse.setJudul(picture.getTitle());
            photoResponse.setId_gambar(picture.getIdGambar());
            photoResponse.setDeskripsi(picture.getDescription());
            photoResponse.setUploaded_at(picture.getUploadedAt());
            photoResponse.setImage_url("/uploads/" + picture.getUrl());
            responses.add(photoResponse);
        }
        return responses;
    }

    public List<PhotoResponse> getAllPictureByQuery(String query, Integer idTag) {
        List<Picture> photos = pictureRepository.getAllPictureBySearch(query, idTag);
        List<PhotoResponse> responses = new ArrayList<>();
        for (Picture picture : photos) {
            PhotoResponse photoResponse = new PhotoResponse();
            photoResponse.setJudul(picture.getTitle());
            photoResponse.setId_gambar(picture.getIdGambar());
            photoResponse.setDeskripsi(picture.getDescription());
            photoResponse.setUploaded_at(picture.getUploadedAt());
            photoResponse.setImage_url("/uploads/" + picture.getUrl());
            responses.add(photoResponse);
        }
        return responses;
    }

    public int countAllPictures() {
        return pictureRepository.countAllPicture();
    }

    public boolean deletePictureByUserId(Integer idGambar, Integer idUser) {
        if (idGambar == null || idGambar <= 0 || idUser == null || idUser <= 0) {
            throw new IllegalArgumentException("Invalid picture or user ID");
        }
        String storedFilename = pictureRepository.deletePictureByUserId(idGambar, idUser);
        if (storedFilename == null) {
            return false;
        }
        try {
            fileStorageService.delete(storedFilename);
        } catch (IOException e) {
            throw new IllegalStateException("Picture was removed from the database but its file could not be deleted",
                    e);
        }
        return true;
    }

    public PhotoPageResponse getAllPicturesByUserId(int idUser, int page, int size) {
        if (page < 1) {
            throw new IllegalArgumentException("Page must be at least 1");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }

        int offset = (page - 1) * size;
        List<Picture> pictures = pictureRepository.getAllPictureByUserId(idUser, size, offset);
        List<PhotoResponse> responses = new ArrayList<>();

        for (Picture picture : pictures) {
            PhotoResponse response = new PhotoResponse();
            response.setJudul(picture.getTitle());
            response.setId_gambar(picture.getIdGambar());
            response.setDeskripsi(picture.getDescription());
            response.setUploaded_at(picture.getUploadedAt());
            response.setImage_url("/uploads/" + picture.getUrl());
            response.setTags(picture.getTags());
            responses.add(response);
        }

        long totalItems = pictureRepository.countPicturesByUserId(idUser);
        return new PhotoPageResponse(responses, page, size, totalItems);
    }
}
