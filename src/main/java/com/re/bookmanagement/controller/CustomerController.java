package com.re.bookmanagement.controller;

import com.re.bookmanagement.model.dto.CustomerMovieCardDTO;
import com.re.bookmanagement.service.MovieService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/customer")
public class CustomerController {
    private final MovieService movieService;

    public CustomerController(MovieService movieService) {
        this.movieService = movieService;
    }

    /**
     * Hiển thị trang chủ dành cho khách hàng, bao gồm bộ phim nổi bật và danh sách phim đang chiếu.
     */
    @GetMapping("/home")
    public String home(Model model) {
        List<CustomerMovieCardDTO> activeMovies = movieService.getActiveMoviesForCustomer();
        model.addAttribute("heroMovie", activeMovies.isEmpty() ? null : activeMovies.get(0));
        model.addAttribute("featuredMovies", activeMovies.stream().limit(4).toList());
        return "customer/home";
    }
}
