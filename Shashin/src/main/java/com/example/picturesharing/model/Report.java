package com.example.picturesharing.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Report {
    private int idLaporan;
    private int idGambar;
    private String imageUrl;
    private String imageTitle;
    private String reportedBy;
    private String category;
    private String description;
    private String createdAt;
}
