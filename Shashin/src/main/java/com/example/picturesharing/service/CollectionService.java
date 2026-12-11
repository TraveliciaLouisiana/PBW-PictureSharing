package com.example.picturesharing.service;

import java.util.List;
import java.util.ArrayList;

import org.springframework.stereotype.Service;

import com.example.picturesharing.dto.CollectionResponse;
import com.example.picturesharing.model.Picture;
import com.example.picturesharing.model.PhotoCollection;
import com.example.picturesharing.repository.CollectionRepository;

@Service
public class CollectionService {
    private final CollectionRepository collectionRepository;

    public CollectionService(CollectionRepository collectionRepository) {
        this.collectionRepository = collectionRepository;
    }

    public boolean saveToCollectionPhotos(Integer userId, Integer pictureId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        if (pictureId == null || pictureId <= 0) {
            throw new IllegalArgumentException("Invalid picture ID");
        }

        return collectionRepository.saveToCollectionPhotos(userId, pictureId);
    }

    public List<Picture> getCollectionPhotosByUserId(Integer userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }
        return collectionRepository.getCollectionPhotosByUserId(userId);
    }

    public List<CollectionResponse> getCollectionsByUserId(Integer userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        List<PhotoCollection> collections = collectionRepository.getCollectionsByUserId(userId);
        List<CollectionResponse> responses = new ArrayList<>();
        for (PhotoCollection collection : collections) {
            CollectionResponse response = new CollectionResponse();
            response.setId_list(collection.getIdList());
            response.setId_pengguna(collection.getIdPengguna());
            response.setNama_list(collection.getNamaList());
            response.setDeskripsi_list(collection.getDeskripsiList());
            response.setCreated_at(collection.getCreatedAt());
            response.setPhoto_count(collection.getPhotoCount());
            responses.add(response);
        }
        return responses;
    }

    public Integer createCollection(Integer userId, String namaList) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }
        if (namaList == null || namaList.trim().isEmpty()) {
            throw new IllegalArgumentException("Collection name is required");
        }
        String collectionName = namaList.trim();
        if (collectionName.length() > 255) {
            throw new IllegalArgumentException("Collection name is too long");
        }

        return collectionRepository.createCollection(userId, collectionName);
    }
}
