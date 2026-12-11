package com.example.picturesharing.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.picturesharing.service.PictureService;
import com.example.picturesharing.service.TagService;
import com.example.picturesharing.service.UserService;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private TagService tagService;
    private UserService userService;
    private PictureService pictureService;

    public AdminController(TagService tagService, UserService userService, PictureService pictureService) {
        this.tagService = tagService;
        this.userService = userService;
        this.pictureService = pictureService;
    }

    @GetMapping()
    public String dashboard(Model model) {
        model.addAttribute("totalUsers",userService.countRegularUsers());
        model.addAttribute("totalImages", pictureService.countAllPictures());
        model.addAttribute("totalTags", tagService.countAllTags());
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

        var result = userService.getUsers(search, "USER", sortBy, sortDirection, page, size);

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

    @PostMapping("users/edit")
    public String editUser(
    @RequestParam("id") Integer idUser,
    @RequestParam String username,
    @RequestParam String email){
        userService.updateUser(idUser, username, email);
        return "redirect:/admin/users";
    }

    // menghapus user bedasarkan ID
    @PostMapping("/users/delete")
    public String deleteUser(@RequestParam("id") Integer idUser, RedirectAttributes redirectAttributes){
        userService.deleteUser(idUser);
        redirectAttributes.addFlashAttribute("successMessage", "User successfully deleted");
        return "redirect:/admin/users";
    }

    // menampilkan daftar tag
    @GetMapping("/tags")
    public String tags(
        @RequestParam(defaultValue = "") String search, 
        @RequestParam(name = "sortDirection", defaultValue = "ASC") String direction,
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "10") int size,
        Model model) {

        var result = tagService.getAllTags(search, direction, page, size);

        model.addAttribute("tags", result.getTags());
        model.addAttribute("currentPage", result.getCurrentPage());
        model.addAttribute("pageSize", result.getPageSize());
        model.addAttribute("totalItems", result.getTotalItems());
        model.addAttribute("totalPages", result.getTotalPages());
        model.addAttribute("hasNext", result.isHasNext());
        model.addAttribute("hasPrevious", result.isHasPrevious());
        
        model.addAttribute("search", search);
        model.addAttribute("sortDirection", direction);
        return "tags";
    }

    @PostMapping("/tags/add")
    public String addTag(@RequestParam("namaTag") String namaTag){
        tagService.addTag(namaTag);
        return "redirect:/admin/tags";
    }

    @PostMapping("tags/delete")
    public String deletetag(@RequestParam("id") Integer idTag){
        tagService.deleteTag(idTag);
        return "redirect:/admin/tags";
    }
}
