package com.re.bookmanagement.controller;

import com.re.bookmanagement.service.BookingService;
import com.re.bookmanagement.service.MovieService;
import com.re.bookmanagement.service.ShowtimeService;
import com.re.bookmanagement.service.UserService;
import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.Year;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final MovieService movieService;
    private final ShowtimeService showtimeService;
    private final BookingService bookingService;
    private final UserService userService;

    public AdminController(MovieService movieService,
                           ShowtimeService showtimeService,
                           BookingService bookingService,
                           UserService userService) {
        this.movieService = movieService;
        this.showtimeService = showtimeService;
        this.bookingService = bookingService;
        this.userService = userService;
    }

    /**
     * Hiển thị trang chủ dành cho quản trị viên (Admin), hiển thị thống kê tổng quan (phim, lịch chiếu, vé đặt, người dùng) và phim nổi bật.
     */
    @GetMapping("/home")
    public String home(Model model) {
        long movieCount = movieService.getAllMovies().size();
        long showtimeCount = showtimeService.getAllShowtimes().size();
        long bookingCount = bookingService.countAllBookings();
        long userCount = userService.getUserStats().getTotal();

        model.addAttribute("movieCount", movieCount);
        model.addAttribute("showtimeCount", showtimeCount);
        model.addAttribute("bookingCount", bookingCount);
        model.addAttribute("userCount", userCount);
        model.addAttribute("currentYear", Year.now().getValue());

        List<String> topMovies = movieService.getTopMovieTitles(4);
        model.addAttribute("topMovies", topMovies);
        model.addAttribute("topMovieRates", List.of(85, 72, 68, 60));
        return "admin/home";
    }
}
