package com.example.picturesharing.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PhotoCollection {
    private int idList;
    private int idPengguna;
    private String namaList;
    private String deskripsiList;
    private String createdAt;
    private long photoCount;
}
