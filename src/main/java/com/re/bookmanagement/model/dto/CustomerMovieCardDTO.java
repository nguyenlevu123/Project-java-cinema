package com.re.bookmanagement.model.dto;

import java.util.List;

public class CustomerMovieCardDTO {
    private Long id;
    private String title;
    private String posterUrl;
    private int durationMinutes;
    private List<String> genres;

    public CustomerMovieCardDTO() {
    }

    public CustomerMovieCardDTO(Long id, String title, String posterUrl, int durationMinutes, List<String> genres) {
        this.id = id;
        this.title = title;
        this.posterUrl = posterUrl;
        this.durationMinutes = durationMinutes;
        this.genres = genres;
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

    public List<String> getGenres() {
        return genres;
    }

    public void setGenres(List<String> genres) {
        this.genres = genres;
    }
}
