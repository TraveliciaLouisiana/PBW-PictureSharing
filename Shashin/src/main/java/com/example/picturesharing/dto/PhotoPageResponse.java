package com.example.picturesharing.dto;

import java.util.List;
import lombok.Data;

@Data
public class PhotoPageResponse {
    private List<PhotoResponse> photos;
    private int currentPage;
    private int pageSize;
    private long totalItems;
    private int totalPages;
    private boolean hasNext;
    private boolean hasPrevious;

    public PhotoPageResponse(List<PhotoResponse> photos, int currentPage, int pageSize, long totalItems) {
        this.photos = photos;
        this.currentPage = currentPage;
        this.pageSize = pageSize;
        this.totalItems = totalItems;
        this.totalPages = (int) Math.ceil((double) totalItems / pageSize);
        this.hasNext = currentPage < totalPages;
        this.hasPrevious = currentPage > 1;
    }
}
