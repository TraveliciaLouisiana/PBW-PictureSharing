package com.example.demo.user;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import com.example.demo.dto.SignUpClass;

@Controller
public class UserController {
    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/sign-up")
    public String signUp(Model model) {
        model.addAttribute("signUpForm", new SignUpClass());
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
}
