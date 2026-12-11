package com.example.picturesharing.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.picturesharing.model.Tag;
import com.example.picturesharing.repository.TagRepository;

@Service 
public class TagService {
    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository){
        this.tagRepository = tagRepository;
    }

    public List<Tag> getAllTags(String search, String sortDirection){
        return tagRepository.findAllTags(search, sortDirection);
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
