package com.example.picturesharing.controller;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.picturesharing.service.PictureService;
import com.example.picturesharing.service.TagService;
import com.example.picturesharing.service.UserService;

import jakarta.servlet.http.HttpSession;

import com.example.picturesharing.service.ReportService;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private TagService tagService;
    private UserService userService;
    private PictureService pictureService;
    private ReportService reportService;

    public AdminController(TagService tagService, UserService userService, PictureService pictureService,
            ReportService reportService) {
        this.tagService = tagService;
        this.userService = userService;
        this.pictureService = pictureService;
        this.reportService = reportService;
    }

    @GetMapping()
    public String dashboard(Model model) {
        model.addAttribute("totalUsers", userService.countRegularUsers());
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
            @RequestParam String email) {
        userService.updateUser(idUser, username, email);
        return "redirect:/admin/users";
    }

    // menghapus user bedasarkan ID
    @PostMapping("/users/delete")
    public String deleteUser(@RequestParam("id") Integer idUser, RedirectAttributes redirectAttributes) {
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
    public String addTag(@RequestParam("namaTag") String namaTag, RedirectAttributes redirectAttributes) {
        try {
            tagService.addTag(namaTag);
            redirectAttributes.addFlashAttribute("successMessage", "Tag added successfully");
        }catch (DuplicateKeyException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Tag already exist");
        }
     
        return "redirect:/admin/tags";
    }

    @PostMapping("tags/delete")
    public String deletetag(@RequestParam("id") Integer idTag) {
        tagService.deleteTag(idTag);
        return "redirect:/admin/tags";
    }

    // Reports
    @GetMapping("/reports")
    public String reports(
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        var result = reportService.getReports(category, search, sortBy, sortDirection, page, size);

        model.addAttribute("reports", result.getReports());
        model.addAttribute("currentPage", result.getCurrentPage());
        model.addAttribute("pageSize", result.getPageSize());
        model.addAttribute("totalItems", result.getTotalItems());
        model.addAttribute("totalPages", result.getTotalPages());
        model.addAttribute("hasNext", result.isHasNext());
        model.addAttribute("hasPrevious", result.isHasPrevious());
        model.addAttribute("category", category);
        model.addAttribute("search", search);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDirection", sortDirection);

        return "reports";
    }

    // menolak laporan (gambar tidak dihapus)
    @PostMapping("/reports/{idLaporan}/dismiss")
    public String dismissReport(@PathVariable int idLaporan, HttpSession session, RedirectAttributes redirectAttributes) {
        boolean success = reportService.dismissReport(idLaporan);

        if (success) {
            redirectAttributes.addFlashAttribute("success", "Report dismissed successfully.");
        } else {
            redirectAttributes.addFlashAttribute("error", "Failed to dismiss report.");
        }

        return "redirect:/admin/reports";
    }

    // menghapus gambar yang dilaporkan
    @PostMapping("/reports/{idLaporan}/delete-image") 
    public String deleteReportedImage(@PathVariable int idLaporan, HttpSession session,RedirectAttributes redirectAttributes) {
        boolean success = reportService.deleteReportedImage(idLaporan);

        if (success) {
            redirectAttributes.addFlashAttribute("success", "Image deleted successfully.");
        } else {
            redirectAttributes.addFlashAttribute("error", "Failed to delete image.");
        }

        return "redirect:/admin/reports";
    }
}
