package com.example.picturesharing;

import com.example.picturesharing.config.SecurityConfig;
import com.example.picturesharing.controller.UserController;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication; // Perbaikan di sini
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import({ SecurityConfig.class, UserController.class })
public class PictureSharingApplication {
    public static void main(String[] args) {
        SpringApplication.run(PictureSharingApplication.class, args);
    }
}
