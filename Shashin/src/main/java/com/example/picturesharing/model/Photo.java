package com.example.picturesharing.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Photo {
    private int idGambar;
    private String title;
    private String description;
    private String url;
    private String uploadedAt;
}
