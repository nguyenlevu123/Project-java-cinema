package com.re.bookmanagement.model.dto;

import com.re.bookmanagement.model.entity.MovieStatus;

import java.time.LocalDate;
import java.util.List;

public class CustomerMovieDetailDTO {
    private Long id;
    private String title;
    private String description;
    private String posterUrl;
    private int durationMinutes;
    private LocalDate releaseDate;
    private List<String> genres;
    private MovieStatus status;

    public CustomerMovieDetailDTO() {
    }

    public CustomerMovieDetailDTO(Long id, String title, String description, String posterUrl,
                                  int durationMinutes, LocalDate releaseDate,
                                  List<String> genres, MovieStatus status) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.posterUrl = posterUrl;
        this.durationMinutes = durationMinutes;
        this.releaseDate = releaseDate;
        this.genres = genres;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public List<String> getGenres() {
        return genres;
    }

    public void setGenres(List<String> genres) {
        this.genres = genres;
    }

    public MovieStatus getStatus() {
        return status;
    }

    public void setStatus(MovieStatus status) {
        this.status = status;
    }
}
