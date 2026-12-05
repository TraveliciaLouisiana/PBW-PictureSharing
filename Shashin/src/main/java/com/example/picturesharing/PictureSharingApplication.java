package com.example.picturesharing;

import com.example.demo.Config.SecurityConfig;
import com.example.demo.user.UserController;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication; // Perbaikan di sini
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import({SecurityConfig.class, UserController.class})
public class PictureSharingApplication {
    public static void main(String[] args) {
        SpringApplication.run(PictureSharingApplication.class, args);
    }
}
