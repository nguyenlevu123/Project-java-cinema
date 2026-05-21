package com.re.bookmanagement.model.dto;

import com.re.bookmanagement.model.entity.BookingStatus;

import java.time.LocalDateTime;

public class StaffBookingRowDTO {
    private Long bookingId;
    private String customerName;
    private String customerEmail;
    private long totalAmount;
    private BookingStatus status;
    private LocalDateTime createdAt;
    private long ticketCount;

    public StaffBookingRowDTO(Long bookingId,
                              String customerName,
                              String customerEmail,
                              long totalAmount,
                              BookingStatus status,
                              LocalDateTime createdAt,
                              long ticketCount) {
        this.bookingId = bookingId;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = createdAt;
        this.ticketCount = ticketCount;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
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

    public long getTicketCount() {
        return ticketCount;
    }
}

