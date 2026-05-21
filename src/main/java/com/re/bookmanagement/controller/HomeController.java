package com.re.bookmanagement.controller;

import com.re.bookmanagement.model.entity.Role;
import com.re.bookmanagement.web.SessionUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    /**
     * Trang gốc của ứng dụng: kiểm tra vai trò người dùng trong phiên làm việc và chuyển hướng đến trang chủ tương ứng (Admin/Staff/Customer), hoặc về trang đăng nhập nếu chưa xác thực.
     */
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
