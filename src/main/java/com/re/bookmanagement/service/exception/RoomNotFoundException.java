package com.re.bookmanagement.service.exception;

public class RoomNotFoundException extends RuntimeException {
    public RoomNotFoundException(long id) {
        super("Room not found: " + id);
    }
}

