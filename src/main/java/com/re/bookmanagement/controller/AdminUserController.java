package com.re.bookmanagement.controller;

import com.re.bookmanagement.model.dto.UserForm;
import com.re.bookmanagement.model.dto.UserStatsDTO;
import com.re.bookmanagement.model.entity.Role;
import com.re.bookmanagement.model.entity.User;
import com.re.bookmanagement.model.entity.UserStatus;
import com.re.bookmanagement.service.UserService;
import com.re.bookmanagement.service.exception.EmailAlreadyExistsException;
import com.re.bookmanagement.service.exception.UserDeleteConflictException;
import com.re.bookmanagement.service.exception.UserNotFoundException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {
    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String list(
            @RequestParam(value = "q", required = false) String q,
            @RequestParam(value = "role", required = false) Role role,
            @RequestParam(value = "status", required = false) UserStatus status,
            Model model
    ) {
        UserStatsDTO stats = userService.getUserStats();
        
        
        List<User> filteredUsers = userService.searchUsers(q, role, status);

        model.addAttribute("users", filteredUsers);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("role", role);
        model.addAttribute("status", status);

        model.addAttribute("userTotal", stats.getTotal());
        model.addAttribute("userStaff", stats.getStaffCount());
        model.addAttribute("userCustomer", stats.getCustomerCount());
        model.addAttribute("userLocked", stats.getLockedCount());

        model.addAttribute("allRoles", Role.values());
        model.addAttribute("allStatuses", UserStatus.values());

        return "admin/users/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        if (!model.containsAttribute("userForm")) {
            UserForm form = new UserForm();
            form.setRole(Role.CUSTOMER);
            form.setStatus(UserStatus.ACTIVE);
            model.addAttribute("userForm", form);
        }
        model.addAttribute("mode", "create");
        model.addAttribute("actionUrl", "/admin/users/save");
        model.addAttribute("allRoles", Role.values());
        model.addAttribute("allStatuses", UserStatus.values());
        return "admin/users/form";
    }

    @PostMapping("/save")
    public String save(
            @Valid @ModelAttribute("userForm") UserForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        
        if (form.getPassword() == null || form.getPassword().trim().isEmpty()) {
            bindingResult.rejectValue("password", "NotBlank", "Mật khẩu không được để trống khi tạo mới");
        } else if (form.getPassword().length() < 6 || form.getPassword().length() > 100) {
            bindingResult.rejectValue("password", "Size", "Mật khẩu phải từ 6 đến 100 ký tự");
        }

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.userForm", bindingResult);
            redirectAttributes.addFlashAttribute("userForm", form);
            return "redirect:/admin/users/create";
        }

        try {
            userService.create(form);
        } catch (EmailAlreadyExistsException e) {
            bindingResult.rejectValue("email", "email.exists", "Email này đã được sử dụng");
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.userForm", bindingResult);
            redirectAttributes.addFlashAttribute("userForm", form);
            return "redirect:/admin/users/create";
        }

        redirectAttributes.addFlashAttribute("userSaved", true);
        return "redirect:/admin/users";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable("id") long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            if (!model.containsAttribute("userForm")) {
                model.addAttribute("userForm", userService.getUserFormById(id));
            }
            model.addAttribute("mode", "edit");
            model.addAttribute("userId", id);
            model.addAttribute("actionUrl", "/admin/users/update/" + id);
            model.addAttribute("allRoles", Role.values());
            model.addAttribute("allStatuses", UserStatus.values());
            return "admin/users/form";
        } catch (UserNotFoundException e) {
            redirectAttributes.addFlashAttribute("userNotFound", true);
            return "redirect:/admin/users";
        }
    }

    @PostMapping("/update/{id}")
    public String update(
            @PathVariable("id") long id,
            @Valid @ModelAttribute("userForm") UserForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        
        if (form.getPassword() != null && !form.getPassword().trim().isEmpty()) {
            if (form.getPassword().length() < 6 || form.getPassword().length() > 100) {
                bindingResult.rejectValue("password", "Size", "Mật khẩu phải từ 6 đến 100 ký tự");
            }
        }

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.userForm", bindingResult);
            redirectAttributes.addFlashAttribute("userForm", form);
            return "redirect:/admin/users/edit/" + id;
        }

        try {
            userService.update(id, form);
        } catch (UserNotFoundException e) {
            redirectAttributes.addFlashAttribute("userNotFound", true);
            return "redirect:/admin/users";
        } catch (EmailAlreadyExistsException e) {
            bindingResult.rejectValue("email", "email.exists", "Email này đã được sử dụng");
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.userForm", bindingResult);
            redirectAttributes.addFlashAttribute("userForm", form);
            return "redirect:/admin/users/edit/" + id;
        }

        redirectAttributes.addFlashAttribute("userUpdated", true);
        return "redirect:/admin/users";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable("id") long id, RedirectAttributes redirectAttributes) {
        try {
            userService.delete(id);
            redirectAttributes.addFlashAttribute("userDeleted", true);
        } catch (UserNotFoundException e) {
            redirectAttributes.addFlashAttribute("userNotFound", true);
        } catch (UserDeleteConflictException e) {
            redirectAttributes.addFlashAttribute("userDeleteConflict", true);
        }
        return "redirect:/admin/users";
    }
}
