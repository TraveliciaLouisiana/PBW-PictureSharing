package com.example.picturesharing.dto;

import java.util.List;

import lombok.Data;

// class ini berfungsi untuk membungkus pagination
@Data 
public class UserPageResponse {
    private List<UserResponse> users;
    private int currentPage;
    private int pageSize;
    private long totalItems;
    private int totalPages;
    private boolean hasNext;
    private boolean hasPrevious;

    public UserPageResponse(List<UserResponse> users, int currentPage, int pageSize, long totalItems) {
        this.users = users;
        this.currentPage = currentPage;
        this.pageSize = pageSize;
        this.totalItems = totalItems;
        this.totalPages = (int) Math.ceil((double) totalItems / pageSize);
        this.hasNext = currentPage < totalPages;
        this.hasPrevious = currentPage > 1;
    }
}
