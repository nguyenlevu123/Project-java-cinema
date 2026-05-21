package com.re.bookmanagement.model.dto;

import com.re.bookmanagement.model.entity.BookingStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CounterBookingDetailDTO {
    private Long bookingId;
    private String customerName;
    private String email;
    private String movieTitle;
    private String roomName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private long totalAmount;
    private BookingStatus status;
    private LocalDateTime createdAt;

    private List<CounterTicketDTO> tickets = new ArrayList<>();

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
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

    public long getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(long totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<CounterTicketDTO> getTickets() {
        return tickets;
    }

    public void setTickets(List<CounterTicketDTO> tickets) {
        this.tickets = tickets;
    }

    public int getTicketCount() {
        return tickets != null ? tickets.size() : 0;
    }

    public boolean isIssued() {
        if (tickets == null || tickets.isEmpty()) return false;
        for (CounterTicketDTO t : tickets) {
            if (t.getIssuedAt() == null) return false;
        }
        return true;
    }

    public boolean isCheckedIn() {
        if (tickets == null || tickets.isEmpty()) return false;
        for (CounterTicketDTO t : tickets) {
            if (t.getCheckedInAt() == null) return false;
        }
        return true;
    }
}

