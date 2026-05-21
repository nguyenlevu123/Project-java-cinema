package com.re.bookmanagement.model.dto;

import com.re.bookmanagement.model.entity.BookingStatus;

import java.time.LocalDateTime;

public class BookingHistoryDTO {
    private Long bookingId;
    private String movieTitle;
    private String roomName;
    private LocalDateTime startTime;
    private int ticketCount;
    private long totalAmount;
    private BookingStatus status;
    private LocalDateTime createdAt;

    public BookingHistoryDTO(Long bookingId,
                             String movieTitle,
                             String roomName,
                             LocalDateTime startTime,
                             long totalAmount,
                             BookingStatus status,
                             LocalDateTime createdAt,
                             long ticketCount) {
        this.bookingId = bookingId;
        this.movieTitle = movieTitle;
        this.roomName = roomName;
        this.startTime = startTime;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = createdAt;
        this.ticketCount = (int) ticketCount;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public String getRoomName() {
        return roomName;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public int getTicketCount() {
        return ticketCount;
    }

    public long getTotalAmount() {
        return totalAmount;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

