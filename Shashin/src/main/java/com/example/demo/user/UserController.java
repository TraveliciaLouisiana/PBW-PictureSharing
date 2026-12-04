package com.example.demo.user;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.stereotype.Controller;

@Controller
public class UserController {
    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/sign-up")
    public String signUp() {
        return "sign-up";
    }

    @PostMapping("/sign-up")
    public String signUpPost() {
        return "sign-up";
    }

    @GetMapping("/log-in")
    public String logIn() {
        return "log-in";
    }

    @PostMapping("/login")
    public String logInPost() {
        return "log-in";
    }

    @GetMapping("/profile")
    public String profilePage(){
        return "profile";
    }

    @GetMapping ("/admin")
    public String adminPage(){
        return "admin";
    }
}
