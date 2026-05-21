package com.re.bookmanagement.service.exception;

public class ShowtimeNotBookableException extends RuntimeException {
    public ShowtimeNotBookableException() {
        super("Showtime is not available for booking");
    }
}

