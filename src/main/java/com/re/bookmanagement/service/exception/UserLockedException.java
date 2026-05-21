package com.re.bookmanagement.service.exception;

public class UserLockedException extends RuntimeException {
    public UserLockedException() {
        super("User account is locked");
    }
}

