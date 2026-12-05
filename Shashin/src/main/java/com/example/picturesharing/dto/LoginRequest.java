package com.example.picturesharing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// class ini merupakan DTO (Data Transfer Object) dimana tempatnya untuk menampung data yang dikirim saat login
public class LoginRequest {
    @NotBlank(message = "Useename cannot be empty")
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters long")
    private String password;

    public String getUsername(){
        return username;
    }

    public void setUsername(String username){
        this.username= username;
    }

    public String getPassword(){
        return password;
    }

    public void setPassword(String password){
        this.password = password;
    }
}
