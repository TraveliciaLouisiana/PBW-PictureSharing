package com.example.picturesharing.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.picturesharing.model.Picture;
import com.example.picturesharing.model.User;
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

    @PostMapping("/{idList}/photos")
    public String savePhotoToCollections(@PathVariable Integer idList,
            @RequestParam Integer pictureId, Authentication authentication) {
        var user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        collectionService.saveToCollectionPhotos(user.getIdUser(), pictureId, idList);

        return "redirect:/explore?photoId=" + pictureId;
    }

    @GetMapping("/status/{pictureId}")
    @ResponseBody
    public boolean isPictureSaved(@PathVariable Integer pictureId, Authentication authentication) {
        var user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return collectionService.isPictureSavedByUser(user.getIdUser(), pictureId);
    }

    @GetMapping("/{idList}/photos")
    @ResponseBody
    public List<Picture> getSavedPhotos(@PathVariable Integer idList, Authentication authentication) {
        var user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return collectionService.getCollectionPhotosByUserId(user.getIdUser(), idList);
    }

    @PostMapping("/{idList}/photos/{pictureId}/remove")
    public String removePhotoFromCollection(@PathVariable Integer idList, @PathVariable Integer pictureId,
            Authentication authentication) {
        var user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        collectionService.removePhotoFromCollection(user.getIdUser(), idList, pictureId);
        return "redirect:/collection/" + idList;
    }

    @PostMapping("/create")
    public String createCollection(
            @RequestParam("collectionTitle") String namaList,
            @RequestHeader(value = "Referer", required = false) String referer,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        try {
            collectionService.createCollection(user.getIdUser(), namaList);
        } catch (IllegalArgumentException e) {
            String returnPage = referer != null && referer.contains("/explore") ? "explore" : "profile";
            redirectAttributes.addFlashAttribute("collectionError", e.getMessage());
            redirectAttributes.addFlashAttribute("openCreateCollection", true);
            return "redirect:/" + returnPage;
        }

        return "redirect:/profile";
    }
}
