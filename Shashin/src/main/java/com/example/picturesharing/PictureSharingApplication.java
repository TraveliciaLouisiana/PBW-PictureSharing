package com.example.picturesharing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication; 
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@EnableAspectJAutoProxy 
@SpringBootApplication
public class PictureSharingApplication {
    public static void main(String[] args) {
        SpringApplication.run(PictureSharingApplication.class, args);
    }
}
