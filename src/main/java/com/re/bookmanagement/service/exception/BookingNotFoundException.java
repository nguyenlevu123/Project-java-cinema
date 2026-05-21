package com.re.bookmanagement.service.exception;

public class BookingNotFoundException extends RuntimeException {
    public BookingNotFoundException(long id) {
        super("Booking not found: " + id);
    }
}

