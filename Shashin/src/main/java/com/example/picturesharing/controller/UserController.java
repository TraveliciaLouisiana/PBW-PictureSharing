package com.example.picturesharing.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import com.example.picturesharing.dto.LoginRequest;
import com.example.picturesharing.dto.RegisterRequest;
import com.example.picturesharing.dto.UploadPhoto;
import com.example.picturesharing.exception.BadRequestException;
import com.example.picturesharing.model.User;
import com.example.picturesharing.repository.UserRepository;
import com.example.picturesharing.service.AuthService;
import com.example.picturesharing.service.PictureService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class UserController {
    private final AuthService authService;
    private final UserRepository userRepository;
    private final PictureService pictureService;

    public UserController(AuthService authService, UserRepository userRepository, PictureService pictureService) {
        this.authService = authService;
        this.userRepository = userRepository;
        this.pictureService = pictureService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/sign-up")
    public String signUpView(Model model) {
        model.addAttribute("signUpForm", new RegisterRequest());
        return "sign-up";
    }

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

    @GetMapping("/log-in")
    public String logInView() {
        return "log-in";
    }
    // kalau mau manual pake login req sendiri, sementara gw pake security config
    // buat post login (pros)
    // referensi dan alur ada di readme
    // @PostMapping("/login")
    // public String logInPost(@Valid @ModelAttribute("logInForm") LoginRequest
    // loginRequest,
    // BindingResult bindingResult, Model model) {
    // if (bindingResult.hasErrors()) {
    // return "log-in";
    // }
    // return "log-in";
    // }

    @GetMapping("/explore")
    public String explorePage(Model model) {
        model.addAttribute("postPhoto", new UploadPhoto());
        model.addAttribute("photos", pictureService.getAllPicture());
        return "explore";
    }

    @PostMapping("/explore")
    public String uploadPost(@Valid @ModelAttribute("postPhoto") UploadPhoto uploadPhoto, BindingResult bindingResult,
            Authentication authentication, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("openUploadForm", true);
            return "explore";
        } else {
            String username = authentication.getName();
            try {
                User user = userRepository.findByUsername(username)
                        .orElseThrow(() -> new UsernameNotFoundException("User not found"));
                pictureService.uploadPicture(user.getIdUser(), uploadPhoto.getTitle(), uploadPhoto.getDescription(),
                        uploadPhoto.getFile());
                return "redirect:/explore";
            } catch (IOException e) {
                bindingResult.reject("failed.Upload", "failed to store the picture, try again!");
                model.addAttribute("openUploadForm", true);
                return "explore";
            }
        }
    }

    @GetMapping("/profile")
    public String profilePage() {
        return "profile";
    }

    @GetMapping("/admin")
    public String adminPage() {
        return "admin";
    }

    @GetMapping("/admin/users")
    public String users() {
        return "users";
    }

    @GetMapping("/admin/tags")
    public String tags() {
        return "tags";
    }
}
