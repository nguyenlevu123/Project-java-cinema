package com.re.bookmanagement.controller;

import com.re.bookmanagement.model.dto.MovieForm;
import com.re.bookmanagement.model.dto.MovieStatsDTO;
import com.re.bookmanagement.model.entity.Movie;
import com.re.bookmanagement.model.entity.MovieStatus;
import com.re.bookmanagement.service.MovieService;
import com.re.bookmanagement.service.exception.InvalidGenreSelectionException;
import com.re.bookmanagement.service.exception.MovieNotFoundException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/movies")
public class AdminMovieController {
    private final MovieService movieService;

    public AdminMovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    /**
     * Hiển thị danh sách phim có bộ lọc (tìm kiếm, thể loại, trạng thái) và thống kê số lượng.
     */
    @GetMapping
    public String list(
            @RequestParam(value = "q", required = false) String q,
            @RequestParam(value = "genreId", required = false) Long genreId,
            @RequestParam(value = "status", required = false) MovieStatus status,
            Model model
    ) {
        List<Movie> filtered = movieService.searchMovies(q, genreId, status);
        MovieStatsDTO stats = movieService.getMovieStats();
        Map<Long, String> movieGenreNames = movieService.getGenreNamesMap(filtered);

        model.addAttribute("movies", filtered);
        model.addAttribute("movieGenreNames", movieGenreNames);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("genreId", genreId);
        model.addAttribute("status", status);

        model.addAttribute("movieTotal", stats.getTotal());
        model.addAttribute("movieNow", stats.getActiveNow());
        model.addAttribute("movieSoon", stats.getUpcoming());
        model.addAttribute("movieInactive", stats.getInactive());

        addLookups(model);
        return "admin/movies/list";
    }

    /**
     * Hiển thị form tạo mới phim với một số giá trị mặc định.
     */
    @GetMapping("/create")
    public String createForm(Model model) {
        if (!model.containsAttribute("movieForm")) {
            MovieForm form = new MovieForm();
            
            form.setStatus(movieService.getAllMovieStatuses()[0]);
            form.setTicketPrice(75_000L);
            model.addAttribute("movieForm", form);
        }
        addLookups(model);
        model.addAttribute("mode", "create");
        model.addAttribute("actionUrl", "/admin/movies/save");
        return "admin/movies/form";
    }

    /**
     * Xử lý lưu thông tin phim mới (có kiểm tra dữ liệu hợp lệ và bắt lỗi thể loại).
     */
    @PostMapping("/save")
    public String save(
            @Valid @ModelAttribute("movieForm") MovieForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.movieForm", bindingResult);
            redirectAttributes.addFlashAttribute("movieForm", form);
            return "redirect:/admin/movies/create";
        }

        try {
            movieService.create(form);
        } catch (InvalidGenreSelectionException e) {
            bindingResult.rejectValue("genreIds", "genres.invalid", "Select valid genres");
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.movieForm", bindingResult);
            redirectAttributes.addFlashAttribute("movieForm", form);
            return "redirect:/admin/movies/create";
        }

        redirectAttributes.addFlashAttribute("movieSaved", true);
        return "redirect:/admin/movies";
    }

    /**
     * Hiển thị thông tin chi tiết của một bộ phim.
     */
    @GetMapping("/{id}")
    public String detail(@PathVariable("id") long id, Model model) {
        Movie movie = movieService.getMovieById(id);
        model.addAttribute("movie", movie);
        return "admin/movies/detail";
    }

    /**
     * Hiển thị form cập nhật thông tin phim cho phim có ID tương ứng.
     */
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable("id") long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            if (!model.containsAttribute("movieForm")) {
                model.addAttribute("movieForm", movieService.getMovieFormById(id));
            }
            addLookups(model);
            model.addAttribute("mode", "edit");
            model.addAttribute("movieId", id);
            model.addAttribute("actionUrl", "/admin/movies/update/" + id);
            return "admin/movies/form";
        } catch (MovieNotFoundException e) {
            redirectAttributes.addFlashAttribute("movieNotFound", true);
            return "redirect:/admin/movies";
        }
    }

    /**
     * Xử lý cập nhật thông tin phim sau khi người dùng chỉnh sửa.
     */
    @PostMapping("/update/{id}")
    public String update(
            @PathVariable("id") long id,
            @Valid @ModelAttribute("movieForm") MovieForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.movieForm", bindingResult);
            redirectAttributes.addFlashAttribute("movieForm", form);
            return "redirect:/admin/movies/edit/" + id;
        }

        try {
            movieService.update(id, form);
        } catch (MovieNotFoundException e) {
            redirectAttributes.addFlashAttribute("movieNotFound", true);
            return "redirect:/admin/movies";
        } catch (InvalidGenreSelectionException e) {
            bindingResult.rejectValue("genreIds", "genres.invalid", "Select valid genres");
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.movieForm", bindingResult);
            redirectAttributes.addFlashAttribute("movieForm", form);
            return "redirect:/admin/movies/edit/" + id;
        }

        redirectAttributes.addFlashAttribute("movieUpdated", true);
        return "redirect:/admin/movies/" + id;
    }

    /**
     * Xóa một bộ phim theo ID.
     */
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable("id") long id, RedirectAttributes redirectAttributes) {
        try {
            movieService.delete(id);
            redirectAttributes.addFlashAttribute("movieDeleted", true);
        } catch (MovieNotFoundException e) {
            redirectAttributes.addFlashAttribute("movieNotFound", true);
        }
        return "redirect:/admin/movies";
    }

    /**
     * Thêm danh sách thể loại và trạng thái phim vào model phục vụ việc hiển thị ở giao diện.
     */
    private void addLookups(Model model) {
        model.addAttribute("allGenres", movieService.getAllGenres());
        model.addAttribute("statuses", movieService.getAllMovieStatuses());
    }
}
