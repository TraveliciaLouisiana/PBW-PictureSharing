package com.example.picturesharing.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.picturesharing.model.Tag;
import com.example.picturesharing.model.User;
import com.example.picturesharing.repository.UserRepository;
import com.example.picturesharing.service.TagService;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private UserRepository userRepository;
    private TagService tagService;

    public AdminController(UserRepository userRepository, TagService tagService) {
        this.userRepository = userRepository;
        this.tagService = tagService;
    }

    @GetMapping()
    public String dashboard() {
        return "admin";
    }

    @GetMapping("/users")
    public String users(@RequestParam(defaultValue = "") String search, Model model) {
        List<User> users = userRepository.findAllUsers(search, "USER", "username", "ASC", 20, 0);

        model.addAttribute("users", users);
        model.addAttribute("search", search);
        return "users";
    }

    @GetMapping("/tags")
    public String tags(Model model){
        List<Tag> tags = tagService.getAllTags();
        model.addAttribute("tags",tags);
        return "tags";
    }
}
