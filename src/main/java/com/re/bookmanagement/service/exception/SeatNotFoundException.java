package com.re.bookmanagement.service.exception;

public class SeatNotFoundException extends RuntimeException {
    public SeatNotFoundException(long id) {
        super("Seat not found: " + id);
    }
}

