package com.re.bookmanagement.service.exception;

public class BookingAccessDeniedException extends RuntimeException {
    public BookingAccessDeniedException() {
        super("Access denied to booking");
    }
}

