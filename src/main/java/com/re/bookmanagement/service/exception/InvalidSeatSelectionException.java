package com.re.bookmanagement.service.exception;

public class InvalidSeatSelectionException extends RuntimeException {
    public InvalidSeatSelectionException() {
        super("Invalid seat selection");
    }
}

