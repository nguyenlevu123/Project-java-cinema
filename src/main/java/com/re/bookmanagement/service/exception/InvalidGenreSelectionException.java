package com.re.bookmanagement.service.exception;

public class InvalidGenreSelectionException extends RuntimeException {
    public InvalidGenreSelectionException() {
        super("Invalid genre selection");
    }
}

