package com.example.picturesharing.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.example.picturesharing.model.Tag;
import com.example.picturesharing.service.TagService;
//handle http req untuk tag
@RestController
@RequestMapping("/api/tags")
public class TagController {
    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    // ambil semau tag trus di return format JSON
    @GetMapping
    public List<Tag> getAllTags() {
        return tagService.getAllTags("", "");
    }

    // nambahin tag
    @PostMapping
    public ResponseEntity<String> addTag(@RequestBody Tag tag) {
        try {
            tagService.addTag(tag.getNamaTag());
            return ResponseEntity.status(HttpStatus.CREATED).body("Successfully add tag");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // hapus tag base on id
    @DeleteMapping("/{idTag}")
    public ResponseEntity<String> deleteTag(@PathVariable Integer idTag) {
        try {
            int rowsDeleted = tagService.deleteTag(idTag);
            if (rowsDeleted == 0) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Can not found tag");
            }
            return ResponseEntity.ok("Successfully delete tag");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ubah nama tag base on ID tag
    @RequestMapping(
        value = "/{idTag}", 
        method = RequestMethod.PUT
    )
    public ResponseEntity<String> updateTag(
            @PathVariable Integer idTag,
            @RequestBody Tag tag) {
        try {
            int rowsUpdated = tagService.updateTag(idTag, tag.getNamaTag());

            if (rowsUpdated == 0) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Tag not found");
            }
            return ResponseEntity.ok("Successfully update tag");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
