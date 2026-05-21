package com.re.bookmanagement.service.exception;

public class ShowtimeConflictException extends RuntimeException {
    public ShowtimeConflictException() {
        super("Room schedule conflict");
    }
}

