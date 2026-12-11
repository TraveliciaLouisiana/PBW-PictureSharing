package com.example.picturesharing.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import com.example.picturesharing.model.User;
import com.example.picturesharing.model.Picture;
import com.example.picturesharing.repository.UserRepository;
import com.example.picturesharing.service.CollectionService;

@Controller
@RequestMapping("/api/collections")
public class CollectionController {
    private final CollectionService collectionService;
    private final UserRepository userRepository;

    public CollectionController(CollectionService collectionService, UserRepository userRepository) {
        this.collectionService = collectionService;
        this.userRepository = userRepository;
    }

    @PostMapping("/{pictureId}")
    @ResponseBody
    public ResponseEntity<Void> savePhoto(@PathVariable Integer pictureId, Authentication authentication) {
        var user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        boolean saved = collectionService.saveToCollectionPhotos(user.getIdUser(), pictureId);

        return saved ? ResponseEntity.status(HttpStatus.CREATED).build() : ResponseEntity.ok().build();
    }

    @GetMapping
    @ResponseBody
    public List<Picture> getSavedPhotos(Authentication authentication) {
        var user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return collectionService.getCollectionPhotosByUserId(user.getIdUser());
    }

    @PostMapping("/create")
    public String createCollection(@RequestParam("collectionTitle") String namaList, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        collectionService.createCollection(user.getIdUser(), namaList);

        return "redirect:/profile";
    }
}