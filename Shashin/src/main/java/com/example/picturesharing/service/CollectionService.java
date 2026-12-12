package com.example.picturesharing.service;

import java.util.List;
import java.util.ArrayList;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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

    public boolean saveToCollectionPhotos(Integer userId, Integer pictureId, Integer idList) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        if (pictureId == null || pictureId <= 0) {
            throw new IllegalArgumentException("Invalid picture ID");
        }
        if (idList == null || idList <= 0) {
            throw new IllegalArgumentException("Invalid collection ID");
        }

        return collectionRepository.saveToCollectionPhotos(userId, pictureId, idList);
    }

    public boolean isPictureSavedByUser(Integer userId, Integer pictureId) {
        if (userId == null || userId <= 0 || pictureId == null || pictureId <= 0) {
            throw new IllegalArgumentException("Invalid user or picture ID");
        }
        return collectionRepository.isPictureSavedByUser(userId, pictureId);
    }

    public List<Picture> getCollectionPhotosByUserId(Integer userId, Integer idList) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }
        return collectionRepository.getCollectionPhotosByUserId(userId, idList);
    }

    public boolean removePhotoFromCollection(Integer userId, Integer idList, Integer pictureId) {
        if (userId == null || userId <= 0 || idList == null || idList <= 0 || pictureId == null || pictureId <= 0) {
            throw new IllegalArgumentException("Invalid user, collection, or picture ID");
        }
        return collectionRepository.removePhotoFromCollection(userId, idList, pictureId);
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

    public CollectionResponse getCollectionByIdAndUserId(Integer userId, Integer idList) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }
        if (idList == null || idList <= 0) {
            throw new IllegalArgumentException("Invalid collection ID");
        }

        PhotoCollection collection = collectionRepository.getCollectionByIdAndUserId(userId, idList)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Collection not found"));

        CollectionResponse response = new CollectionResponse();
        response.setId_list(collection.getIdList());
        response.setId_pengguna(collection.getIdPengguna());
        response.setNama_list(collection.getNamaList());
        response.setDeskripsi_list(collection.getDeskripsiList());
        response.setCreated_at(collection.getCreatedAt());
        response.setPhoto_count(collection.getPhotoCount());
        return response;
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
