package com.re.bookmanagement.service;

import com.re.bookmanagement.model.dto.BookingDetailDTO;
import com.re.bookmanagement.model.dto.BookingForm;
import com.re.bookmanagement.model.dto.BookingHistoryDTO;
import com.re.bookmanagement.model.dto.SeatViewDTO;
import com.re.bookmanagement.model.entity.Booking;
import com.re.bookmanagement.model.entity.Showtime;

import java.util.List;

public interface BookingService {
    List<Showtime> getAvailableShowtimes();

    Showtime getValidShowtimeForBooking(long showtimeId);

    List<SeatViewDTO> getSeatMapForShowtime(long showtimeId);

    List<SeatViewDTO> getSeatViewsForShowtime(Long showtimeId);

    List<SeatViewDTO> getSelectedSeatsForConfirm(long showtimeId, List<Long> seatIds);

    long calculateTotalAmount(long showtimeId, int seatCount);

    Booking createBooking(long userId, BookingForm form);

    Booking getBookingWithShowtime(long bookingId);

    List<BookingHistoryDTO> getBookingHistoryByUserId(Long userId);

    BookingDetailDTO getBookingDetail(Long bookingId, Long userId);

    
    boolean canCancelBooking(Long bookingId, Long currentUserId);

    void cancelBooking(Long bookingId, Long currentUserId);

    long countAllBookings();
}
