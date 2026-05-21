package com.re.bookmanagement.controller;

import com.re.bookmanagement.model.dto.ShowtimeViewDTO;
import com.re.bookmanagement.service.ShowtimeService;
import com.re.bookmanagement.service.exception.ShowtimeNotBookableException;
import com.re.bookmanagement.service.exception.ShowtimeNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/customer/showtimes")
public class CustomerShowtimeController {
    private final ShowtimeService showtimeService;

    public CustomerShowtimeController(ShowtimeService showtimeService) {
        this.showtimeService = showtimeService;
    }

    @GetMapping
    public String list() {
        return "redirect:/customer/movies";
    }

    @GetMapping("/{showtimeId}")
    public String detail(@PathVariable("showtimeId") long showtimeId,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        try {
            ShowtimeViewDTO dto = showtimeService.getShowtimeViewDetail(showtimeId);
            model.addAttribute("showtime", dto);
            return "customer/showtimes/detail";
        } catch (ShowtimeNotFoundException e) {
            redirectAttributes.addFlashAttribute("showtimeNotAvailable", true);
            return "redirect:/customer/movies";
        } catch (ShowtimeNotBookableException e) {
            redirectAttributes.addFlashAttribute("showtimeEnded", true);
            return "redirect:/customer/movies";
        }
    }
}
