package com.re.bookmanagement.controller;

import com.re.bookmanagement.model.dto.LoginForm;
import com.re.bookmanagement.model.dto.RegisterForm;
import com.re.bookmanagement.service.AuthService;
import com.re.bookmanagement.service.exception.EmailAlreadyExistsException;
import com.re.bookmanagement.service.exception.InvalidCredentialsException;
import com.re.bookmanagement.service.exception.UserLockedException;
import com.re.bookmanagement.web.SessionUser;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class AuthController {
    public static final String SESSION_USER_KEY = "SESSION_USER";

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/register")  
    public String registerForm(Model model) {
        if (!model.containsAttribute("registerForm")) {
            model.addAttribute("registerForm", new RegisterForm());
        }
        return "auth/register";
    }  

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerForm") RegisterForm form, BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) { 
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.registerForm", bindingResult);
            redirectAttributes.addFlashAttribute("registerForm", form);
            return "redirect:/auth/register";
        }

        try {
            authService.register(form);
        } catch (EmailAlreadyExistsException e) {
            bindingResult.rejectValue("email", "email.exists", "Email already exists");
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.registerForm", bindingResult);
            redirectAttributes.addFlashAttribute("registerForm", form);
            return "redirect:/auth/register";
        }

        redirectAttributes.addFlashAttribute("registerSuccess", true);
        return "redirect:/auth/login";
    }

    @GetMapping("/login")
    public String loginForm(Model model) {
        if (!model.containsAttribute("loginForm")) {
            model.addAttribute("loginForm", new LoginForm());
        }
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(
            @Valid @ModelAttribute("loginForm") LoginForm form,
            BindingResult bindingResult,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.loginForm", bindingResult);
            redirectAttributes.addFlashAttribute("loginForm", form);
            return "redirect:/auth/login";
        }

        try {
            SessionUser su = authService.login(form);
            session.setAttribute(SESSION_USER_KEY, su);
            return "redirect:/";
        } catch (InvalidCredentialsException e) {
            bindingResult.reject("login.invalid", "Invalid email or password");
        } catch (UserLockedException e) {
            bindingResult.reject("login.locked", "Your account is locked");
        }

        redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.loginForm", bindingResult);
        redirectAttributes.addFlashAttribute("loginForm", form);
        return "redirect:/auth/login";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/auth/login";
    }
}

