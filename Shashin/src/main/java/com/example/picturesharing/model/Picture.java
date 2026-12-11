package com.example.picturesharing.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Picture {
    private int idGambar;
    private String pengguna;
    private String title;
    private String description;
    private String url;
    private String uploadedAt;
    private String[] tags;
}
