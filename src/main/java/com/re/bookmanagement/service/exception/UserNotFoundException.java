package com.re.bookmanagement.service.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(long userId) {
        super("User not found: " + userId);
    }
}

