package com.re.bookmanagement.controller;

import com.re.bookmanagement.model.dto.ShowtimeForm;
import com.re.bookmanagement.model.entity.Showtime;
import com.re.bookmanagement.service.ShowtimeService;
import com.re.bookmanagement.service.exception.MovieNotFoundException;
import com.re.bookmanagement.service.exception.RoomNotFoundException;
import com.re.bookmanagement.service.exception.ShowtimeConflictException;
import com.re.bookmanagement.service.exception.ShowtimeNotFoundException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/admin/showtimes")
public class AdminShowtimeController {
    private final ShowtimeService showtimeService;

    public AdminShowtimeController(ShowtimeService showtimeService) {
        this.showtimeService = showtimeService;
    }

    /**
     * Hiển thị danh sách lịch chiếu, nạp form tạo mới lịch chiếu trống và thống kê số lịch chiếu trong ngày.
     */
    @GetMapping
    public String list(Model model) {
        java.util.List<Showtime> all = showtimeService.getAllShowtimes();
        model.addAttribute("showtimes", all);
        if (!model.containsAttribute("showtimeForm")) {
            ShowtimeForm f = new ShowtimeForm();
            f.setStatus(showtimeService.getAllStatuses()[0]);
            model.addAttribute("showtimeForm", f);
        }
        addLookups(model);

        LocalDate today = LocalDate.now();
        long todayShowtimeCount = showtimeService.countTodayShowtimes();
        model.addAttribute("todayShowtimeCount", todayShowtimeCount);
        model.addAttribute("fillRatePct", 0); 

        model.addAttribute("now", LocalDateTime.now());
        model.addAttribute("today", today.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        return "admin/showtimes/list";
    }

    /**
     * Chuyển hướng yêu cầu tạo mới về trang danh sách lịch chiếu.
     */
    @GetMapping("/create")
    public String createForm(Model model) {
        return "redirect:/admin/showtimes";
    }

    /**
     * Xử lý lưu lịch chiếu mới (kiểm tra tính hợp lệ, phát hiện trùng lịch chiếu phòng và lỗi liên kết phim/phòng).
     */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("showtimeForm") ShowtimeForm form,
                       BindingResult bindingResult,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.showtimeForm", bindingResult);
            redirectAttributes.addFlashAttribute("showtimeForm", form);
            return "redirect:/admin/showtimes";
        }

        try {
            showtimeService.create(form);
            redirectAttributes.addFlashAttribute("showtimeSaved", true);
            return "redirect:/admin/showtimes";
        } catch (ShowtimeConflictException e) {
            bindingResult.reject("showtime.conflict", "Room is already booked for this time range");
        } catch (MovieNotFoundException | RoomNotFoundException e) {
            bindingResult.reject("showtime.invalidRef", "Movie/Room not found");
        }

        redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.showtimeForm", bindingResult);
        redirectAttributes.addFlashAttribute("showtimeForm", form);
        return "redirect:/admin/showtimes";
    }

    /**
     * Hiển thị chi tiết của một lịch chiếu cụ thể theo ID.
     */
    @GetMapping("/{id}")
    public String detail(@PathVariable("id") long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Showtime s = showtimeService.getShowtimeById(id);
            model.addAttribute("showtime", s);
            return "admin/showtimes/detail";
        } catch (ShowtimeNotFoundException e) {
            redirectAttributes.addFlashAttribute("showtimeNotFound", true);
            return "redirect:/admin/showtimes";
        }
    }

    /**
     * Hiển thị form chỉnh sửa lịch chiếu cho lịch chiếu có ID tương ứng.
     */
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable("id") long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            if (!model.containsAttribute("showtimeForm")) {
                model.addAttribute("showtimeForm", showtimeService.getShowtimeFormById(id));
            }
            addLookups(model);
            model.addAttribute("mode", "edit");
            model.addAttribute("showtimeId", id);
            return "admin/showtimes/form";
        } catch (ShowtimeNotFoundException e) {
            redirectAttributes.addFlashAttribute("showtimeNotFound", true);
            return "redirect:/admin/showtimes";
        }
    }

    /**
     * Xử lý cập nhật thông tin lịch chiếu sau khi người dùng chỉnh sửa (kiểm tra tính hợp lệ và trùng lịch phòng).
     */
    @PostMapping("/update/{id}")
    public String update(@PathVariable("id") long id,
                         @Valid @ModelAttribute("showtimeForm") ShowtimeForm form,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.showtimeForm", bindingResult);
            redirectAttributes.addFlashAttribute("showtimeForm", form);
            return "redirect:/admin/showtimes/edit/" + id;
        }

        try {
            showtimeService.update(id, form);
            redirectAttributes.addFlashAttribute("showtimeUpdated", true);
            return "redirect:/admin/showtimes/" + id;
        } catch (ShowtimeNotFoundException e) {
            redirectAttributes.addFlashAttribute("showtimeNotFound", true);
            return "redirect:/admin/showtimes";
        } catch (ShowtimeConflictException e) {
            bindingResult.reject("showtime.conflict", "Room is already booked for this time range");
        } catch (MovieNotFoundException | RoomNotFoundException e) {
            bindingResult.reject("showtime.invalidRef", "Movie/Room not found");
        }

        redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.showtimeForm", bindingResult);
        redirectAttributes.addFlashAttribute("showtimeForm", form);
        return "redirect:/admin/showtimes/edit/" + id;
    }

    /**
     * Xóa một lịch chiếu cụ thể theo ID.
     */
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable("id") long id, RedirectAttributes redirectAttributes) {
        try {
            showtimeService.delete(id);
            redirectAttributes.addFlashAttribute("showtimeDeleted", true);
        } catch (ShowtimeNotFoundException e) {
            redirectAttributes.addFlashAttribute("showtimeNotFound", true);
        }
        return "redirect:/admin/showtimes";
    }

    /**
     * Nạp toàn bộ danh sách Phim, Phòng chiếu và Trạng thái lịch chiếu vào model cho select box hiển thị.
     */
    private void addLookups(Model model) {
        model.addAttribute("movies", showtimeService.getAllMovies());
        model.addAttribute("rooms", showtimeService.getAllRooms());
        model.addAttribute("statuses", showtimeService.getAllStatuses());
    }
}
