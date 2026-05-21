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

    @GetMapping("/create")
    public String createForm(Model model) {
        
        return "redirect:/admin/showtimes";
    }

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

    private void addLookups(Model model) {
        model.addAttribute("movies", showtimeService.getAllMovies());
        model.addAttribute("rooms", showtimeService.getAllRooms());
        model.addAttribute("statuses", showtimeService.getAllStatuses());
    }
}
