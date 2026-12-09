package com.example.picturesharing.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Picture {
    private Integer idGambar;
    private String judul;
    private String deskripsi;
    private String imageUrl;
}
