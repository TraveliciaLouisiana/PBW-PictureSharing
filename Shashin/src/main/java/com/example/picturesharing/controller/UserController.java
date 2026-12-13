package com.example.picturesharing.controller;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.picturesharing.dto.RegisterRequest;
import com.example.picturesharing.dto.ReportRequest;
import com.example.picturesharing.dto.UploadPhoto;
import com.example.picturesharing.exception.BadRequestException;
import com.example.picturesharing.model.Picture;
import com.example.picturesharing.model.User;
import com.example.picturesharing.repository.UserRepository;
import com.example.picturesharing.service.AuthService;
import com.example.picturesharing.service.CollectionService;
import com.example.picturesharing.service.PictureService;
import com.example.picturesharing.service.ReportService;
import com.example.picturesharing.service.TagService;
import com.example.picturesharing.service.UserService;

import jakarta.validation.Valid;

@Controller
public class UserController {
    // authentication service
    private final AuthService authService;
    // user repository services
    private final UserRepository userRepository;
    // picture services
    private final PictureService pictureService;
    // tag services
    private final TagService tagService;
    // collection services
    private final CollectionService collectionService;
    // report services
    private final ReportService reportService;

    public UserController(AuthService authService, UserRepository userRepository, PictureService pictureService,
            TagService tagService, CollectionService collectionService, ReportService reportService) {
        this.authService = authService;
        this.userRepository = userRepository;
        this.pictureService = pictureService;
        this.tagService = tagService;
        this.collectionService = collectionService;
        this.reportService = reportService;
    }

    // get mapping landing page
    @GetMapping("/")
    public String index() {
        return "index";
    }

    // get mapping sign-up form
    @GetMapping("/sign-up")
    public String signUpView(Model model) {
        model.addAttribute("signUpForm", new RegisterRequest());
        return "sign-up";
    }

    // post mapping for sign-up
    @PostMapping("/sign-up")
    public String signUp(@Valid @ModelAttribute("signUpForm") RegisterRequest registerRequest,
            BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return "sign-up";
        } else if (!registerRequest.getPassword().equals(registerRequest.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "error.signUpForm", "make sure the password is match");
            return "sign-up";
        } else {
            try {
                authService.register(registerRequest);
            } catch (BadRequestException e) {
                bindingResult.reject("error.signUpForm", e.getMessage());
                return "sign-up";
            }
            return "redirect:/log-in";
        }
    }

    // get mapping login form
    @GetMapping("/log-in")
    public String logInView() {
        return "log-in";
    }

    // Bagian Tag
    private void addTagToModel(Model model) {
        model.addAttribute("tags", tagService.getAllTags("", ""));
    }

    private void addPhotosToModel(Model model) {
        model.addAttribute("photos", pictureService.getAllPicture());
    }

    // search by query and filter and retrieve all pics in explore
    @GetMapping("/explore")
    public String explorePage(@RequestParam(required = false, defaultValue = "false") boolean openUpload,
            @RequestParam(required = false) Integer tagId,
            @RequestParam(required = false) String query, Model model, Authentication authentication) {
        String searchQuery = query == null ? "" : query.trim();
        Integer selectedTagId = tagId != null && tagId > 0 ? tagId : null;
        boolean hasQuery = !searchQuery.isEmpty();
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        model.addAttribute("postPhoto", new UploadPhoto());
        model.addAttribute("collections", collectionService.getCollectionsByUserId(user.getIdUser()));
        addTagToModel(model);
        model.addAttribute("openUploadForm", openUpload);
        model.addAttribute("selectedTagId", selectedTagId);
        model.addAttribute("query", searchQuery);
        model.addAttribute("photos", !hasQuery
                ? (selectedTagId == null
                        ? pictureService.getAllPicture()
                        : pictureService.getAllPictureByTags(selectedTagId))
                : pictureService.getAllPictureByQuery(searchQuery, selectedTagId));
        return "explore";
    }

    // get detail picture in explore page
    @GetMapping("/explore/photo/{idGambar}")
    @ResponseBody
    public Picture photoDetail(@PathVariable int idGambar) {
        return pictureService.getPictureDetail(idGambar);
    }

    // get detail picture in profile page
    @GetMapping("/profile/photo/{idGambar}")
    @ResponseBody
    public Picture pictureProfileDetail(@PathVariable int idGambar, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return pictureService.getPictureDetailByUserId(user.getIdUser(), idGambar);
    }

    // upload picture from explore
    @PostMapping("/explore")
    public String uploadPost(
            @Valid @ModelAttribute("postPhoto") UploadPhoto uploadPhoto, BindingResult bindingResult,
            Authentication authentication, Model model) {

        if (uploadPhoto.getFile() == null || uploadPhoto.getFile().isEmpty()) {
            bindingResult.rejectValue("file", "error.postPhoto", "Please select a photo");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("openUploadForm", true);
            addTagToModel(model);
            addPhotosToModel(model);
            return "explore";
        } else {
            String username = authentication.getName();
            try {
                User user = userRepository.findByUsername(username)
                        .orElseThrow(() -> new UsernameNotFoundException("User not found"));
                pictureService.uploadPicture(
                        user.getIdUser(),
                        uploadPhoto.getTitle(),
                        uploadPhoto.getDescription(),
                        uploadPhoto.getFile(),
                        uploadPhoto.getTagIds());
                return "redirect:/explore";
            } catch (IOException e) {
                bindingResult.reject("failed.Upload", "failed to store the picture, try again!");
                model.addAttribute("openUploadForm", true);
                addTagToModel(model);
                addPhotosToModel(model);
                return "explore";
            }
        }
    }

    // get mapping profile page
    @GetMapping("/profile")
    public String profilePage(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size,
            Model model, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow(
                () -> new UsernameNotFoundException("User not found"));
        model.addAttribute("userInfo", user);
        model.addAttribute("collections", collectionService.getCollectionsByUserId(user.getIdUser()));

        var result = pictureService.getAllPicturesByUserId(user.getIdUser(), page, size);
        model.addAttribute("photos", result.getPhotos());
        model.addAttribute("currentPage", result.getCurrentPage());
        model.addAttribute("pageSize", result.getPageSize());
        model.addAttribute("totalItems", result.getTotalItems());
        model.addAttribute("totalPages", result.getTotalPages());
        model.addAttribute("hasNext", result.isHasNext());
        model.addAttribute("hasPrevious", result.isHasPrevious());
        return "profile";
    }

    // edit data user post mapping
    @PostMapping("/profile")
    public String updateProfile(@RequestParam String username, @RequestParam String email,
            Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        UserService userService = new UserService(userRepository);
        userService.updateUser(user.getIdUser(), username, email);
        return "redirect:/profile";
    }

    // getmapping list collection
    @GetMapping("/collection/{idList}")
    public String collectionPage(@PathVariable Integer idList, Model model, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("user not found"));
        model.addAttribute("collection", collectionService.getCollectionByIdAndUserId(user.getIdUser(), idList));
        model.addAttribute("username", user.getUsername());
        model.addAttribute("photos", collectionService.getCollectionPhotosByUserId(user.getIdUser(), idList));
        return "collections";
    }

    // delete photo in profile
    @PostMapping("/profile/photo/{idGambar}/delete")
    public String deleteProfilePhoto(@PathVariable Integer idGambar, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        pictureService.deletePictureByUserId(idGambar, user.getIdUser());
        return "redirect:/profile";
    }

    // report picture post mapping
    @PostMapping("/report")
    public String submitReport(@ModelAttribute ReportRequest reportRequest, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        reportService.createReport(user.getIdUser(), reportRequest);
        return "redirect:/explore?photoId=" + reportRequest.getIdGambar();
    }
}
