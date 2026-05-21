package com.re.bookmanagement.model.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

public class BookingForm {
    @NotNull(message = "Showtime is required")
    private Long showtimeId;

    @NotEmpty(message = "Select at least one seat")
    private List<Long> seatIds = new ArrayList<>();

    public Long getShowtimeId() {
        return showtimeId;
    }

    public void setShowtimeId(Long showtimeId) {
        this.showtimeId = showtimeId;
    }

    public List<Long> getSeatIds() {
        return seatIds;
    }

    public void setSeatIds(List<Long> seatIds) {
        this.seatIds = seatIds;
    }
}

