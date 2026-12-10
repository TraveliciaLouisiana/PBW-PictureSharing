package com.example.picturesharing.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.picturesharing.model.Tag;
import com.example.picturesharing.service.TagService;
import com.example.picturesharing.service.UserService;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private TagService tagService;
    private UserService userService;

    public AdminController(TagService tagService, UserService userService) {
        this.tagService = tagService;
        this.userService = userService;
    }

    @GetMapping()
    public String dashboard() {
        return "admin";
    }

    // menampilkan daftar user 
    @GetMapping("/users")
    public String users(@RequestParam(defaultValue = "") String search,
            @RequestParam(required = false) String role,
            @RequestParam(defaultValue = "username") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDirection,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        var result = userService.getUsers(search, role, sortBy, sortDirection, page, size);

        model.addAttribute("users", result.getUsers());
        model.addAttribute("currentPage", result.getCurrentPage());
        model.addAttribute("pageSize", result.getPageSize());
        model.addAttribute("totalItems", result.getTotalItems());
        model.addAttribute("totalPages", result.getTotalPages());
        model.addAttribute("hasNext", result.isHasNext());
        model.addAttribute("hasPrevious", result.isHasPrevious());
        
        model.addAttribute("search", search);
        model.addAttribute("role", role);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDirection", sortDirection);
        return "users";
    }

    // menghapus user bedasarkan ID
    @PostMapping("/users/delete/{idUser}")
    public String deleteUser(@PathVariable Integer idUser, RedirectAttributes redirectAttributes){
        userService.deleteUser(idUser);
        redirectAttributes.addFlashAttribute("successMessage", "User successfully deleted");
        return "redirect:/admin/users";
    }

    // menampilkan daftar tag
    @GetMapping("/tags")
    public String tags(Model model) {
        List<Tag> tags = tagService.getAllTags();
        model.addAttribute("tags", tags);
        return "tags";
    }
}
