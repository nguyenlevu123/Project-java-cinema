package com.re.bookmanagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccessDeniedController {
    /**
     * Hiển thị trang báo lỗi khi người dùng không có quyền truy cập vào tài nguyên yêu cầu.
     */
    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }
}
