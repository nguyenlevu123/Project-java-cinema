package com.re.bookmanagement.service.impl;

import com.re.bookmanagement.model.dto.BookingDetailDTO;
import com.re.bookmanagement.model.dto.StaffBookingRowDTO;
import com.re.bookmanagement.model.entity.Booking;
import com.re.bookmanagement.model.entity.BookingStatus;
import com.re.bookmanagement.repository.BookingRepository;
import com.re.bookmanagement.repository.TicketRepository;
import com.re.bookmanagement.service.StaffBookingService;
import com.re.bookmanagement.service.exception.BookingCancelException;
import com.re.bookmanagement.service.exception.BookingNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class StaffBookingServiceImpl implements StaffBookingService {
    private final BookingRepository bookingRepository;
    private final TicketRepository ticketRepository;

    public StaffBookingServiceImpl(BookingRepository bookingRepository,
                                   TicketRepository ticketRepository) {
        this.bookingRepository = bookingRepository;
        this.ticketRepository = ticketRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StaffBookingRowDTO> getBookingsForShowtime(Long showtimeId) {
        if (showtimeId == null) {
            return java.util.Collections.emptyList();
        }
        return bookingRepository.findStaffBookingsByShowtimeId(showtimeId);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingDetailDTO getBookingDetailForStaff(Long bookingId) {
        Booking b = bookingRepository.findDetailByIdWithJoins(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        BookingDetailDTO dto = new BookingDetailDTO();
        dto.setBookingId(b.getId());
        dto.setCustomerName(b.getUser() != null ? b.getUser().getFullName() : null);
        dto.setEmail(b.getUser() != null ? b.getUser().getEmail() : null);
        dto.setMovieTitle(b.getShowtime().getMovie().getTitle());
        dto.setRoomName(b.getShowtime().getRoom().getName());
        dto.setStartTime(b.getShowtime().getStartTime());
        dto.setEndTime(b.getShowtime().getEndTime());
        dto.setTotalAmount(b.getTotalAmount());
        dto.setStatus(b.getStatus());
        dto.setCreatedAt(b.getCreatedAt());

        java.util.List<String> seatNames = new java.util.ArrayList<>();
        if (b.getTickets() != null) {
            for (var t : b.getTickets()) {
                if (t.getSeat() != null && t.getSeat().getSeatName() != null) {
                    seatNames.add(t.getSeat().getSeatName());
                }
            }
        }
        seatNames.sort(String::compareTo);
        dto.setSeats(seatNames);
        dto.setTicketCount(seatNames.size());
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canCancelAsStaff(Long bookingId) {
        Booking b = bookingRepository.findForCancel(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));
        if (b.getStatus() != BookingStatus.CONFIRMED) {
            return false;
        }
        if (b.getShowtime() == null || b.getShowtime().getStartTime() == null) {
            return false;
        }
        return b.getShowtime().getStartTime().isAfter(LocalDateTime.now());
    }

    @Override
    @Transactional
    public void cancelAsStaff(Long bookingId) {
        Booking b = bookingRepository.findForCancel(bookingId)
                .orElseThrow(() -> new BookingCancelException("Khong tim thay don dat ve."));

        if (b.getStatus() == BookingStatus.CANCELLED) {
            throw new BookingCancelException("Don nay da bi huy truoc do.");
        }
        if (b.getStatus() != BookingStatus.CONFIRMED) {
            throw new BookingCancelException("Chi co the huy don o trang thai CONFIRMED.");
        }
        if (b.getShowtime() == null || b.getShowtime().getStartTime() == null) {
            throw new BookingCancelException("Thong tin suat chieu khong hop le.");
        }
        if (!b.getShowtime().getStartTime().isAfter(LocalDateTime.now())) {
            throw new BookingCancelException("Khong the huy vi suat chieu da bat dau.");
        }

        b.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(b);
        ticketRepository.cancelTicketsByBookingId(bookingId);
    }
}

