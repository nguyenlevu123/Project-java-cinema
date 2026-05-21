package com.re.bookmanagement.model.dto;

import java.time.LocalTime;

public class ShowtimeTimeDTO {
    private Long id;
    private LocalTime time;
    private boolean soldOut;

    public ShowtimeTimeDTO() {
    }

    public ShowtimeTimeDTO(Long id, LocalTime time, boolean soldOut) {
        this.id = id;
        this.time = time;
        this.soldOut = soldOut;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public boolean isSoldOut() {
        return soldOut;
    }

    public void setSoldOut(boolean soldOut) {
        this.soldOut = soldOut;
    }
}
