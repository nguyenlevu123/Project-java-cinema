package com.re.bookmanagement.model.dto;

import com.re.bookmanagement.model.entity.ShowtimeStatus;

import java.time.LocalDateTime;

public class ShowtimeViewDTO {
    private Long id;
    private String movieTitle;
    private String posterUrl;
    private String roomName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private ShowtimeStatus status;
    private boolean soldOut;

    public ShowtimeViewDTO() {
    }

    public ShowtimeViewDTO(Long id, String movieTitle, String posterUrl, String roomName,
                           LocalDateTime startTime, LocalDateTime endTime,
                           ShowtimeStatus status, boolean soldOut) {
        this.id = id;
        this.movieTitle = movieTitle;
        this.posterUrl = posterUrl;
        this.roomName = roomName;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.soldOut = soldOut;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public ShowtimeStatus getStatus() {
        return status;
    }

    public void setStatus(ShowtimeStatus status) {
        this.status = status;
    }

    public boolean isSoldOut() {
        return soldOut;
    }

    public void setSoldOut(boolean soldOut) {
        this.soldOut = soldOut;
    }
}
