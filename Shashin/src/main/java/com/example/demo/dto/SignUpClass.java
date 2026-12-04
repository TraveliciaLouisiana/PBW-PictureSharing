package com.example.demo.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignUpClass {
    @NotNull(message = "Email tidak boleh kosong")
    @Email(message = "format email tidak valid")
    private String email;
    @NotBlank(message = "Password tidak boleh kosong")
    @Size(min = 4, max = 60, message = "Password harus 4-60 karakter!")
    private String password;
    @NotBlank(message = "Password tidak boleh kosong")
    @Size(min = 4, max = 60, message = "Password harus 4-60 karakter!")
    private String confirmPass;
    @NotBlank(message = "Username tidak boleh kosong")
    @Size(min = 4, max = 50, message = "Username harus 4-50 karakter!")
    private String username;
    private String role;
}
