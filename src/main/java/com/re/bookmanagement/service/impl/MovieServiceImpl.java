package com.re.bookmanagement.service.impl;

import com.re.bookmanagement.model.dto.CustomerMovieCardDTO;
import com.re.bookmanagement.model.dto.CustomerMovieDetailDTO;
import com.re.bookmanagement.model.dto.MovieForm;
import com.re.bookmanagement.model.dto.MovieStatsDTO;
import com.re.bookmanagement.model.entity.Genre;
import com.re.bookmanagement.model.entity.Movie;
import com.re.bookmanagement.model.entity.MovieStatus;
import com.re.bookmanagement.repository.GenreRepository;
import com.re.bookmanagement.repository.MovieRepository;
import com.re.bookmanagement.service.MovieService;
import com.re.bookmanagement.service.exception.InvalidGenreSelectionException;
import com.re.bookmanagement.service.exception.MovieNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class MovieServiceImpl implements MovieService {
    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;

    public MovieServiceImpl(MovieRepository movieRepository, GenreRepository genreRepository) {
        this.movieRepository = movieRepository;
        this.genreRepository = genreRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movie> getActiveMovies() {
        return movieRepository.findByStatusOrderByReleaseDateDescTitleAsc(MovieStatus.ACTIVE);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerMovieCardDTO> getActiveMoviesForCustomer() {
        return movieRepository.findByStatusOrderByReleaseDateDescTitleAsc(MovieStatus.ACTIVE)
                .stream()
                .map(this::toCustomerMovieCardDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerMovieDetailDTO getMovieDetailForCustomer(Long movieId) {
        Movie movie = movieRepository.findByIdAndStatus(movieId, MovieStatus.ACTIVE)
                .orElseThrow(() -> new MovieNotFoundException(movieId));
        return toCustomerMovieDetailDTO(movie);
    }

    @Override
    @Transactional(readOnly = true)
    public Movie getMovieById(long id) {
        return movieRepository.findById(id).orElseThrow(() -> new MovieNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public MovieForm getMovieFormById(long id) {
        Movie movie = getMovieById(id);
        MovieForm form = new MovieForm();
        form.setId(movie.getId());
        form.setTitle(movie.getTitle());
        form.setDescription(movie.getDescription());
        form.setDurationMinutes(movie.getDurationMinutes());
        form.setPosterUrl(movie.getPosterUrl());
        form.setReleaseDate(movie.getReleaseDate());
        form.setTicketPrice(movie.getTicketPrice());
        form.setStatus(movie.getStatus());
        form.setGenreIds(movie.getGenres().stream().map(Genre::getId).toList());
        return form;
    }

    @Override
    @Transactional
    public Movie create(MovieForm form) {
        Movie movie = new Movie();
        applyForm(movie, form);
        return movieRepository.save(movie);
    }

    @Override
    @Transactional
    public Movie update(long id, MovieForm form) {
        Movie movie = movieRepository.findById(id).orElseThrow(() -> new MovieNotFoundException(id));
        applyForm(movie, form);
        return movieRepository.save(movie);
    }

    @Override
    @Transactional
    public void delete(long id) {
        if (!movieRepository.existsById(id)) {
            throw new MovieNotFoundException(id);
        }
        movieRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Genre> getAllGenres() {
        return genreRepository.findAll();
    }

    @Override
    public MovieStatus[] getAllMovieStatuses() {
        return MovieStatus.values();
    }

    private void applyForm(Movie movie, MovieForm form) {
        movie.setTitle(form.getTitle() == null ? null : form.getTitle().trim());
        movie.setDescription(form.getDescription() == null ? null : form.getDescription().trim());
        movie.setDurationMinutes(form.getDurationMinutes());
        movie.setPosterUrl(form.getPosterUrl() == null ? null : form.getPosterUrl().trim());
        movie.setReleaseDate(form.getReleaseDate());
        movie.setTicketPrice(form.getTicketPrice() == null ? 0 : form.getTicketPrice());
        movie.setStatus(form.getStatus());

        List<Long> genreIds = form.getGenreIds();
        List<Genre> found = genreRepository.findAllById(genreIds);
        if (found.size() != genreIds.size()) {
            throw new InvalidGenreSelectionException();
        }
        Set<Genre> genreSet = new LinkedHashSet<>(found);
        if (genreSet.isEmpty()) {
            throw new InvalidGenreSelectionException();
        }
        movie.setGenres(genreSet);
    }

    private CustomerMovieCardDTO toCustomerMovieCardDTO(Movie movie) {
        return new CustomerMovieCardDTO(
                movie.getId(),
                movie.getTitle(),
                normalizePosterUrl(movie.getPosterUrl()),
                movie.getDurationMinutes(),
                genreNames(movie)
        );
    }

    private CustomerMovieDetailDTO toCustomerMovieDetailDTO(Movie movie) {
        return new CustomerMovieDetailDTO(
                movie.getId(),
                movie.getTitle(),
                movie.getDescription(),
                normalizePosterUrl(movie.getPosterUrl()),
                movie.getDurationMinutes(),
                movie.getReleaseDate(),
                genreNames(movie),
                movie.getStatus()
        );
    }

    private List<String> genreNames(Movie movie) {
        return movie.getGenres().stream()
                .map(Genre::getName)
                .toList();
    }

    private String normalizePosterUrl(String posterUrl) {
        if (posterUrl == null || posterUrl.isBlank()) {
            return null;
        }
        return posterUrl.trim();
    }

    @Override
    @Transactional(readOnly = true)
    public MovieStatsDTO getMovieStats() {
        LocalDate today = LocalDate.now();
        long total = movieRepository.count();
        long inactive = movieRepository.countByStatus(MovieStatus.INACTIVE);
        long upcoming = movieRepository.countByStatusAndReleaseDateAfter(MovieStatus.ACTIVE, today);
        long activeNow = movieRepository.countByStatusAndReleaseDateBeforeOrNull(MovieStatus.ACTIVE, today);
        return new MovieStatsDTO(total, activeNow, upcoming, inactive);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movie> searchMovies(String q, Long genreId, MovieStatus status) {
        String search = q != null && !q.isBlank() ? q.trim() : null;
        return movieRepository.searchMovies(search, genreId, status);
    }

    @Override
    public Map<Long, String> getGenreNamesMap(List<Movie> movies) {
        Map<Long, String> movieGenreNames = new java.util.LinkedHashMap<>();
        for (Movie movie : movies) {
            String names = movie.getGenres() == null ? "" : movie.getGenres().stream()
                    .map(g -> g.getName() == null ? "" : g.getName())
                    .filter(name -> !name.isBlank())
                    .reduce((left, right) -> left + ", " + right)
                    .orElse("");
            movieGenreNames.put(movie.getId(), names);
        }
        return movieGenreNames;
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getTopMovieTitles(int limit) {
        List<Movie> all = movieRepository.findAll();
        List<String> titles = new java.util.ArrayList<>();
        for (int i = 0; i < all.size() && i < limit; i++) {
            titles.add(all.get(i).getTitle());
        }

        if (titles.isEmpty()) {
            String placeholder = "Chua co phim";
            for (int i = 0; i < limit; i++) titles.add(placeholder);
            return titles;
        }

        
        List<String> padded = new java.util.ArrayList<>(limit);
        for (int i = 0; i < limit; i++) {
            padded.add(titles.get(i % titles.size()));
        }
        return padded;
    }
}
