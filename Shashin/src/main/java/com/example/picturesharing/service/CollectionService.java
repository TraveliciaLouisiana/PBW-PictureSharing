package com.example.picturesharing.service;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.picturesharing.model.Picture;
import com.example.picturesharing.repository.CollectionRepository;

@Service
public class CollectionService {
    private final CollectionRepository collectionRepository;

    public CollectionService(CollectionRepository collectionRepository){
        this.collectionRepository = collectionRepository;
    }

    public boolean saveToCollectionPhotos(Integer userId, Integer pictureId){
        if(userId == null || userId <=0){
            throw new IllegalArgumentException("Invalid user ID");
        }

        if(pictureId == null || pictureId <=0){
            throw new IllegalArgumentException("Invalid picture ID");
        }

        return collectionRepository.saveToCollectionPhotos(userId, pictureId);
    }

    public List<Picture> getCollectionPhotosByUserId(Integer userId){
        if (userId == null || userId <=0 ){
            throw new IllegalArgumentException("Invalid user ID");
        }
        return collectionRepository.getCollectionPhotosByUserId(userId);
    }
}
