package com.re.bookmanagement.service;

import com.re.bookmanagement.model.dto.CounterBookingDetailDTO;

public interface StaffCounterService {
    CounterBookingDetailDTO getBookingDetailForCounter(Long bookingId);

    void markIssued(Long bookingId);

    void markCheckedIn(Long bookingId);
}

