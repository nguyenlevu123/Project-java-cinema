package com.re.bookmanagement.controller;

import com.re.bookmanagement.model.dto.ShowtimeViewDTO;
import com.re.bookmanagement.service.ShowtimeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/staff")
public class StaffController {
    private final ShowtimeService showtimeService;

    public StaffController(ShowtimeService showtimeService) {
        this.showtimeService = showtimeService;
    }

    @GetMapping("/home")
    public String home(Model model) {
        List<ShowtimeViewDTO> showtimes = showtimeService.getAvailableShowtimesForCustomer();
        LocalDate today = LocalDate.now();

        long todayShowtimeCount = showtimes.stream()
                .filter(s -> s.getStartTime() != null && s.getStartTime().toLocalDate().equals(today))
                .count();
        long soldOutShowtimeCount = showtimes.stream()
                .filter(ShowtimeViewDTO::isSoldOut)
                .count();

        model.addAttribute("upcomingShowtimeCount", showtimes.size());
        model.addAttribute("todayShowtimeCount", todayShowtimeCount);
        model.addAttribute("soldOutShowtimeCount", soldOutShowtimeCount);
        model.addAttribute("nextShowtimes", showtimes.stream().limit(5).toList());
        return "staff/home";
    }
}
