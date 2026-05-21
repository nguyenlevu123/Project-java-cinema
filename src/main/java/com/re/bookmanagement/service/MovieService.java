package com.re.bookmanagement.service;

import com.re.bookmanagement.model.dto.CustomerMovieCardDTO;
import com.re.bookmanagement.model.dto.CustomerMovieDetailDTO;
import com.re.bookmanagement.model.dto.MovieForm;
import com.re.bookmanagement.model.dto.MovieStatsDTO;
import com.re.bookmanagement.model.entity.Genre;
import com.re.bookmanagement.model.entity.Movie;
import com.re.bookmanagement.model.entity.MovieStatus;

import java.util.List;
import java.util.Map;

public interface MovieService {
    List<Movie> getAllMovies();

    List<Movie> getActiveMovies();

    List<CustomerMovieCardDTO> getActiveMoviesForCustomer();

    CustomerMovieDetailDTO getMovieDetailForCustomer(Long movieId);

    Movie getMovieById(long id);

    MovieForm getMovieFormById(long id);

    Movie create(MovieForm form);

    Movie update(long id, MovieForm form);

    void delete(long id);

    List<Genre> getAllGenres();

    MovieStatus[] getAllMovieStatuses();

    MovieStatsDTO getMovieStats();

    List<Movie> searchMovies(String q, Long genreId, MovieStatus status);

    Map<Long, String> getGenreNamesMap(List<Movie> movies);

    
    List<String> getTopMovieTitles(int limit);
}
