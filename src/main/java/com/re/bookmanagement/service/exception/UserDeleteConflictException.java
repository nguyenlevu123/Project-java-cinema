package com.re.bookmanagement.service.exception;

public class UserDeleteConflictException extends RuntimeException {
    public UserDeleteConflictException(long userId) {
        super("Cannot delete user with ID " + userId + " because they have booking history");
    }
}
