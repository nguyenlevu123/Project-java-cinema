package com.re.bookmanagement.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;


@ControllerAdvice
public class GlobalModelAttributes {
    @ModelAttribute("sessionUser")
    public SessionUser sessionUser(HttpSession session) {
        if (session == null) return null;
        Object v = session.getAttribute(SessionKeys.SESSION_USER);
        if (v instanceof SessionUser su) {
            return su;
        }
        return null;
    }
}

