package com.example.picturesharing.dto;

import java.util.List;
import com.example.picturesharing.model.Report;


import lombok.Data;

@Data
public class ReportPageResponse {
    private List<Report> reports;
    private int currentPage;
    private int pageSize;
    private long totalItems;
    private int totalPages;
    private boolean hasNext;
    private boolean hasPrevious;

    public ReportPageResponse(List<Report> reports, int currentPage, int pageSize, long totalItems) {
        this.reports = reports;
        this.currentPage = currentPage;
        this.pageSize = pageSize;
        this.totalItems = totalItems;
        this.totalPages = (int) Math.ceil((double) totalItems / pageSize);
        this.hasNext = currentPage < totalPages;
        this.hasPrevious = currentPage > 1;
    }   
}
