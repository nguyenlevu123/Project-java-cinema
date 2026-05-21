package com.re.bookmanagement.controller;

import com.re.bookmanagement.model.dto.CustomerMovieCardDTO;
import com.re.bookmanagement.model.dto.CustomerMovieDetailDTO;
import com.re.bookmanagement.model.dto.DateOptionDTO;
import com.re.bookmanagement.model.dto.ShowtimeGroupDTO;
import com.re.bookmanagement.service.MovieService;
import com.re.bookmanagement.service.ShowtimeService;
import com.re.bookmanagement.service.exception.MovieNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Controller
@RequestMapping("/customer/movies")
public class CustomerMovieController {
    private final MovieService movieService;
    private final ShowtimeService showtimeService;

    public CustomerMovieController(MovieService movieService, ShowtimeService showtimeService) {
        this.movieService = movieService;
        this.showtimeService = showtimeService;
    }

    @GetMapping
    public String list(Model model) {
        List<CustomerMovieCardDTO> movies = movieService.getActiveMoviesForCustomer();
        model.addAttribute("movies", movies);
        return "customer/movies/list";
    }

    @GetMapping("/{movieId}")
    public String detail(@PathVariable("movieId") long movieId,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        try {
            CustomerMovieDetailDTO movie = movieService.getMovieDetailForCustomer(movieId);
            model.addAttribute("movie", movie);
            return "customer/movies/detail";
        } catch (MovieNotFoundException e) {
            redirectAttributes.addFlashAttribute("movieNotFound", true);
            return "redirect:/customer/movies";
        }
    }

    @GetMapping("/{movieId}/showtimes")
    public String showtimes(@PathVariable("movieId") long movieId,
                            @RequestParam(value = "date", required = false)
                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        LocalDate selectedDate = normalizeSelectedDate(date);
        try {
            CustomerMovieDetailDTO movie = movieService.getMovieDetailForCustomer(movieId);
            List<ShowtimeGroupDTO> groupedShowtimes = showtimeService.getShowtimesByMovieAndDate(movieId, selectedDate);

            model.addAttribute("movie", movie);
            model.addAttribute("selectedDate", selectedDate);
            model.addAttribute("dateOptions", buildDateOptions(selectedDate));
            model.addAttribute("groupedShowtimes", groupedShowtimes);
            return "customer/movies/showtimes";
        } catch (MovieNotFoundException e) {
            redirectAttributes.addFlashAttribute("movieNotFound", true);
            return "redirect:/customer/movies";
        }
    }

    private LocalDate normalizeSelectedDate(LocalDate date) {
        LocalDate today = LocalDate.now();
        if (date == null || date.isBefore(today)) {
            return today;
        }
        return date;
    }

    private List<DateOptionDTO> buildDateOptions(LocalDate selectedDate) {
        Locale locale = Locale.forLanguageTag("vi-VN");
        DateTimeFormatter dayFormatter = DateTimeFormatter.ofPattern("EEE", locale);
        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MM", locale);
        LocalDate today = LocalDate.now();

        List<DateOptionDTO> options = new ArrayList<>(14);
        for (int i = 0; i < 14; i++) {
            LocalDate optionDate = today.plusDays(i);
            options.add(new DateOptionDTO(
                    optionDate,
                    optionDate.getDayOfMonth(),
                    dayFormatter.format(optionDate),
                    monthFormatter.format(optionDate),
                    optionDate.equals(selectedDate)
            ));
        }
        return options;
    }
}
