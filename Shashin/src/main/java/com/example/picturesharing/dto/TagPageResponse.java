package com.example.picturesharing.dto;
import java.util.List;

import com.example.picturesharing.model.Tag;

import lombok.Data;

@Data
public class TagPageResponse {
    private List<Tag> tags;
    private int currentPage;
    private int pageSize;
    private long totalItems;
    private int totalPages;
    private boolean hasNext;
    private boolean hasPrevious;

    public TagPageResponse(List<Tag> tags, int currentPage, int pageSize, long totalItems){
        this.tags = tags;
        this.currentPage = currentPage;
        this.pageSize = pageSize;
        this.totalItems = totalItems;
        this.totalPages = (int) Math.ceil((double) totalItems/pageSize);
        this.hasNext = currentPage < totalPages;
        this.hasPrevious = currentPage > 1;
    }
}
