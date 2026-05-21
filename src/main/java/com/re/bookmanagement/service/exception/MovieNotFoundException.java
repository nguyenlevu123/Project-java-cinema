package com.re.bookmanagement.service.exception;

public class MovieNotFoundException extends RuntimeException {
    public MovieNotFoundException(long id) {
        super("Movie not found: " + id);
    }
}

