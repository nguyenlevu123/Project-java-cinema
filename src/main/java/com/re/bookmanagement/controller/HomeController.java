package com.re.bookmanagement.controller;

import com.re.bookmanagement.model.entity.Role;
import com.re.bookmanagement.web.SessionUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @GetMapping("/")
    public String home(HttpSession session) {
        Object v = session.getAttribute(AuthController.SESSION_USER_KEY);
        if (v instanceof SessionUser su) {
            if (su.getRole() == Role.ADMIN) {
                return "redirect:/admin/home";
            }
            if (su.getRole() == Role.STAFF) {
                return "redirect:/staff/home";
            }
            if (su.getRole() == Role.CUSTOMER) {
                return "redirect:/customer/home";
            }
        }
        return "redirect:/auth/login";
    }
}
