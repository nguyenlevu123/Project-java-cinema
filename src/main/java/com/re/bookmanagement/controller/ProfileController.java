package com.re.bookmanagement.controller;

import com.re.bookmanagement.model.dto.ProfileUpdateForm;
import com.re.bookmanagement.model.entity.User;
import com.re.bookmanagement.service.UserService;
import com.re.bookmanagement.web.SessionAuth;
import com.re.bookmanagement.web.SessionUpdater;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProfileController {
    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        Long userId = SessionAuth.getUserId(session);
        User user = userService.getUserById(userId);
        model.addAttribute("user", user);
        return "profile/profile";
    }

    @GetMapping("/profile/edit")
    public String edit(HttpSession session, Model model) {
        Long userId = SessionAuth.getUserId(session);
        User user = userService.getUserById(userId);

        if (!model.containsAttribute("profileUpdateForm")) {
            ProfileUpdateForm form = new ProfileUpdateForm();
            form.setFullName(user.getFullName());
            model.addAttribute("profileUpdateForm", form);
        }
        model.addAttribute("userEmail", user.getEmail());
        return "profile/edit-profile";
    }

    @PostMapping("/profile/update")
    public String update(
            HttpSession session,
            @Valid @ModelAttribute("profileUpdateForm") ProfileUpdateForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.profileUpdateForm", bindingResult);
            redirectAttributes.addFlashAttribute("profileUpdateForm", form);
            return "redirect:/profile/edit";
        }

        Long userId = SessionAuth.getUserId(session);
        User updated = userService.updateProfile(userId, form);
        SessionUpdater.updateFullName(session, updated.getFullName());

        redirectAttributes.addFlashAttribute("profileUpdated", true);
        return "redirect:/profile";
    }
}

