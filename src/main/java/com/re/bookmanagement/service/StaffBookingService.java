package com.re.bookmanagement.service;

import com.re.bookmanagement.model.dto.BookingDetailDTO;
import com.re.bookmanagement.model.dto.StaffBookingRowDTO;

import java.util.List;

public interface StaffBookingService {
    List<StaffBookingRowDTO> getBookingsForShowtime(Long showtimeId);

    BookingDetailDTO getBookingDetailForStaff(Long bookingId);

    boolean canCancelAsStaff(Long bookingId);

    void cancelAsStaff(Long bookingId);
}

