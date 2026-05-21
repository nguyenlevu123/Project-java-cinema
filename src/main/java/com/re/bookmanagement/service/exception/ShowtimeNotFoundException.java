package com.re.bookmanagement.service.exception;

public class ShowtimeNotFoundException extends RuntimeException {
    public ShowtimeNotFoundException(long id) {
        super("Showtime not found: " + id);
    }
}

