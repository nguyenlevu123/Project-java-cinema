package com.re.bookmanagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class PublicAuthController {
    @GetMapping("/login")
    public String login() {
        return "redirect:/auth/login";
    }

    @PostMapping("/login")
    public String loginPost() {
        return "redirect:/auth/login";
    }

    @GetMapping("/register")
    public String register() {
        return "redirect:/auth/register";
    }

    @PostMapping("/register")
    public String registerPost() {
        return "redirect:/auth/register";
    }
}

