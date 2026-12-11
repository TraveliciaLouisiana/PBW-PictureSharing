package com.example.picturesharing.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.picturesharing.model.Tag;
import com.example.picturesharing.repository.TagRepository;
import com.example.picturesharing.dto.TagPageResponse;
@Service 
public class TagService {
    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository){
        this.tagRepository = tagRepository;
    }

    public List<Tag> getAllTags(String search, String sortDirection){
        return tagRepository.findAllTags(search, sortDirection);
    }

    public TagPageResponse getAllTags(String search, String sortDirection, int page, int size){
        if(page < 1){
            throw new IllegalArgumentException("Page must be at least 1");
        }
        if(size < 1 || size > 100 ){
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }

        int offset = (page-1) * size;
        List<Tag> tags = tagRepository.findAllTags(search, sortDirection, size, offset);
        long totalItems = tagRepository.countTags(search);

        return new TagPageResponse(tags, page, size, totalItems);
    }

    public int addTag(String namaTag){
        if (namaTag ==null ||namaTag.trim().isEmpty()){
            throw new IllegalArgumentException("Nama tag can not be empty");
        }
        String namaTagClean = namaTag.trim();
        return tagRepository.save(namaTagClean);
    }

    public int deleteTag(Integer idTag){
        if(idTag == null || idTag <=0){
            throw new IllegalArgumentException("Invalid ID tag");
        }
        return tagRepository.deleteById(idTag);
    }

    public int updateTag(Integer idTag, String namaTag){
        if(idTag == null || idTag <= 0){
            throw new IllegalArgumentException("Invalid ID tag");
        }

        if(namaTag == null || namaTag.trim().isEmpty()){
            throw new IllegalArgumentException("Tag name cannot be empty");
        }

        String namaTagClean = namaTag.trim();
        return tagRepository.updateTag(idTag, namaTagClean);
    }

    public int countAllTags(){
        return tagRepository.countAllTags();
    }
    
}
