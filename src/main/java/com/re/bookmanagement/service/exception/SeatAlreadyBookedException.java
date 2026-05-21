package com.re.bookmanagement.service.exception;

public class SeatAlreadyBookedException extends RuntimeException {
    public SeatAlreadyBookedException() {
        super("Seat already booked");
    }
}

