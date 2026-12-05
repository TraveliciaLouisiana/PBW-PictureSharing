package com.example.picturesharing.dto;

// class ini berfungsi sebagai data user yang dikirim ke frontend
public class UserResponse {
    private Integer idUser;
    private String username;
    private String email;
    private String role;

    public UserResponse(Integer idUser, String username, String email, String role){
        this.idUser = idUser; 
        this.username = username;
        this.email = email;
        this.role = role;
    }

    public Integer getUser(){
        return idUser;
    }

    public String getUsername(){
        return username;
    }

    public String getEmail(){
        return email;
    }

    public String getRole(){
        return role;
    }
}
