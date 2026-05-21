package com.re.bookmanagement.service.impl;

import com.re.bookmanagement.model.dto.CounterBookingDetailDTO;
import com.re.bookmanagement.model.dto.CounterTicketDTO;
import com.re.bookmanagement.model.entity.Booking;
import com.re.bookmanagement.model.entity.BookingStatus;
import com.re.bookmanagement.repository.BookingRepository;
import com.re.bookmanagement.repository.TicketRepository;
import com.re.bookmanagement.service.StaffCounterService;
import com.re.bookmanagement.service.exception.BookingNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class StaffCounterServiceImpl implements StaffCounterService {
    private final BookingRepository bookingRepository;
    private final TicketRepository ticketRepository;

    public StaffCounterServiceImpl(BookingRepository bookingRepository, TicketRepository ticketRepository) {
        this.bookingRepository = bookingRepository;
        this.ticketRepository = ticketRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CounterBookingDetailDTO getBookingDetailForCounter(Long bookingId) {
        Booking b = bookingRepository.findDetailByIdWithJoins(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId != null ? bookingId : -1));

        CounterBookingDetailDTO dto = new CounterBookingDetailDTO();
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

        List<CounterTicketDTO> tickets = new ArrayList<>();
        if (b.getTickets() != null) {
            for (var t : b.getTickets()) {
                CounterTicketDTO ti = new CounterTicketDTO();
                ti.setTicketId(t.getId());
                ti.setSeatName(t.getSeat() != null ? t.getSeat().getSeatName() : null);
                ti.setPrice(t.getPrice());
                ti.setIssuedAt(t.getIssuedAt());
                ti.setCheckedInAt(t.getCheckedInAt());
                tickets.add(ti);
            }
        }
        tickets.sort(Comparator.comparing(CounterTicketDTO::getSeatName, Comparator.nullsLast(String::compareTo)));
        dto.setTickets(tickets);
        return dto;
    }

    @Override
    @Transactional
    public void markIssued(Long bookingId) {
        Booking b = bookingRepository.findWithShowtimeById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId != null ? bookingId : -1));
        if (b.getStatus() != BookingStatus.CONFIRMED) {
            return; 
        }
        ticketRepository.markIssuedAtByBookingId(bookingId, LocalDateTime.now());
    }

    @Override
    @Transactional
    public void markCheckedIn(Long bookingId) {
        Booking b = bookingRepository.findWithShowtimeById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId != null ? bookingId : -1));
        if (b.getStatus() != BookingStatus.CONFIRMED) {
            return;
        }
        ticketRepository.markCheckedInAtByBookingId(bookingId, LocalDateTime.now());
    }
}

