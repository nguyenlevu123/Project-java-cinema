package com.re.bookmanagement.service.exception;

public class ShowtimeSoldOutException extends RuntimeException {
    public ShowtimeSoldOutException() {
        super("Showtime is sold out");
    }
}

