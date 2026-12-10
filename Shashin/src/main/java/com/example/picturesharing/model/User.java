package com.example.picturesharing.model;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Data;

// class ini adalah representasi data pengguna
@Data // pembuatan getter dan setter
@NoArgsConstructor // jika butuh new User() tanpa parameter
@AllArgsConstructor // pembuatan constructor
public class User {
    private Integer idUser;
    private String username;
    private String email;
    private String passwordHash;
    private String confirmPassword;
    private String role;
    private int totalImages;
}
