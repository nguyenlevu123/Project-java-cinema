package com.re.bookmanagement.service.impl;

import com.re.bookmanagement.model.dto.BookingForm;
import com.re.bookmanagement.model.dto.BookingDetailDTO;
import com.re.bookmanagement.model.dto.BookingHistoryDTO;
import com.re.bookmanagement.model.dto.SeatViewDTO;
import com.re.bookmanagement.model.entity.*;
import com.re.bookmanagement.repository.*;
import com.re.bookmanagement.service.BookingService;
import com.re.bookmanagement.service.exception.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class BookingServiceImpl implements BookingService {
    private static final long DEFAULT_SEAT_PRICE_VND = 75_000L;

    private final ShowtimeRepository showtimeRepository;
    private final SeatRepository seatRepository;
    private final TicketRepository ticketRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    public BookingServiceImpl(ShowtimeRepository showtimeRepository,
                              SeatRepository seatRepository,
                              TicketRepository ticketRepository,
                              BookingRepository bookingRepository,
                              UserRepository userRepository) {
        this.showtimeRepository = showtimeRepository;
        this.seatRepository = seatRepository;
        this.ticketRepository = ticketRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Showtime> getAvailableShowtimes() {
        return showtimeRepository.findAvailableForBooking(LocalDateTime.now());
    }

    @Override
    @Transactional(readOnly = true)
    public Showtime getValidShowtimeForBooking(long showtimeId) {
        Showtime s = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new ShowtimeNotFoundException(showtimeId));
        if (s.getStatus() != ShowtimeStatus.SCHEDULED) {
            throw new ShowtimeNotBookableException();
        }
        if (!s.getStartTime().isAfter(LocalDateTime.now())) {
            throw new ShowtimeNotBookableException();
        }
        return s;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SeatViewDTO> getSeatMapForShowtime(long showtimeId) {
        Showtime s = getValidShowtimeForBooking(showtimeId);
        if (isSoldOutInternal(s)) {
            throw new ShowtimeSoldOutException();
        }
        return getSeatViewsForShowtime(s.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SeatViewDTO> getSeatViewsForShowtime(Long showtimeId) {
        if (showtimeId == null) {
            throw new ShowtimeNotFoundException(-1);
        }

        
        Showtime showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new ShowtimeNotFoundException(showtimeId));

        
        Room room = showtime.getRoom();
        if (room == null || room.getId() == null) {
            return java.util.Collections.emptyList();
        }

        
        List<Seat> seats = seatRepository.findByRoomIdOrderByRowLabelAscSeatNumberAsc(room.getId());

        
        Set<Long> bookedSeatIds = new HashSet<>();
        List<Ticket> activeTickets = ticketRepository.findByShowtimeIdAndStatus(showtimeId, TicketStatus.ACTIVE);
        for (Ticket t : activeTickets) {
            if (t.getSeat() != null && t.getSeat().getId() != null) {
                bookedSeatIds.add(t.getSeat().getId());
            }
        }

        
        List<SeatViewDTO> result = new ArrayList<>(seats.size());
        for (Seat seat : seats) {
            boolean booked = bookedSeatIds.contains(seat.getId());
            result.add(new SeatViewDTO(
                    seat.getId(),
                    seat.getSeatName(),
                    seat.getRowLabel(),
                    seat.getSeatNumber(),
                    seat.getStatus(),
                    booked
            ));
        }
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SeatViewDTO> getSelectedSeatsForConfirm(long showtimeId, List<Long> seatIds) {
        Showtime s = getValidShowtimeForBooking(showtimeId);
        if (seatIds == null || seatIds.isEmpty()) {
            throw new InvalidSeatSelectionException();
        }

        if (isSoldOutInternal(s)) {
            throw new ShowtimeSoldOutException();
        }

        
        List<Seat> seats = seatRepository.findAllById(seatIds);
        if (seats.size() != new HashSet<>(seatIds).size()) {
            throw new SeatNotFoundException(-1);
        }
        for (Seat seat : seats) {
            if (!Objects.equals(seat.getRoom().getId(), s.getRoom().getId())) {
                throw new InvalidSeatSelectionException();
            }
        }

        
        List<Ticket> activeTickets = ticketRepository.findByShowtimeIdAndSeatIdInAndStatus(s.getId(), seatIds, TicketStatus.ACTIVE);
        if (!activeTickets.isEmpty()) {
            throw new SeatAlreadyBookedException();
        }

        
        List<SeatViewDTO> dtos = new ArrayList<>(seats.size());
        seats.sort(Comparator.comparing(Seat::getRowLabel).thenComparingInt(Seat::getSeatNumber));
        for (Seat seat : seats) {
            dtos.add(new SeatViewDTO(seat.getId(), seat.getSeatName(), seat.getRowLabel(), seat.getSeatNumber(), seat.getStatus(), false));
        }
        return dtos;
    }

    @Override
    public long calculateTotalAmount(long showtimeId, int seatCount) {
        long seatPrice = DEFAULT_SEAT_PRICE_VND;
        Showtime s = showtimeRepository.findById(showtimeId).orElse(null);
        if (s != null && s.getMovie() != null && s.getMovie().getTicketPrice() > 0) {
            seatPrice = s.getMovie().getTicketPrice();
        }
        return seatCount * seatPrice;
    }

    @Override
    @Transactional
    public Booking createBooking(long userId, BookingForm form) {
        Showtime showtime = getValidShowtimeForBooking(form.getShowtimeId());

        if (isSoldOutInternal(showtime)) {
            throw new ShowtimeSoldOutException();
        }

        List<Long> seatIds = form.getSeatIds();
        if (seatIds == null || seatIds.isEmpty()) {
            throw new InvalidSeatSelectionException();
        }

        
        LinkedHashSet<Long> uniqueSeatIds = new LinkedHashSet<>(seatIds);
        List<Long> normalizedSeatIds = new ArrayList<>(uniqueSeatIds);

        
        List<Seat> seats = seatRepository.findAllById(normalizedSeatIds);
        if (seats.size() != normalizedSeatIds.size()) {
            throw new SeatNotFoundException(-1);
        }
        for (Seat seat : seats) {
            if (!Objects.equals(seat.getRoom().getId(), showtime.getRoom().getId())) {
                throw new InvalidSeatSelectionException();
            }
        }

        
        List<Ticket> existing = ticketRepository.findByShowtimeIdAndSeatIdInAndStatus(showtime.getId(), normalizedSeatIds, TicketStatus.ACTIVE);
        if (!existing.isEmpty()) {
            
            throw new SeatAlreadyBookedException();
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setShowtime(showtime);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setTotalAmount(calculateTotalAmount(showtime.getId(), normalizedSeatIds.size()));

        Booking savedBooking = bookingRepository.save(booking);

        long seatPrice = DEFAULT_SEAT_PRICE_VND;
        if (showtime != null && showtime.getMovie() != null && showtime.getMovie().getTicketPrice() > 0) {
            seatPrice = showtime.getMovie().getTicketPrice();
        }

        
        try {
            for (Seat seat : seats) {
                Ticket t = new Ticket();
                t.setBooking(savedBooking);
                t.setShowtime(showtime);
                t.setSeat(seat);
                t.setPrice(seatPrice);
                t.setStatus(TicketStatus.ACTIVE);
                ticketRepository.save(t);
            }
        } catch (DataIntegrityViolationException e) {
            
            
            throw new SeatAlreadyBookedException();
        }

        return savedBooking;
    }

    @Override
    @Transactional(readOnly = true)
    public Booking getBookingWithShowtime(long bookingId) {
        return bookingRepository.findWithShowtimeById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));
    }

    private boolean isSoldOutInternal(Showtime showtime) {
        long totalSeats = seatRepository.countByRoomId(showtime.getRoom().getId());
        long activeTickets = ticketRepository.countByShowtimeIdAndStatus(showtime.getId(), TicketStatus.ACTIVE);
        return activeTickets >= totalSeats && totalSeats > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingHistoryDTO> getBookingHistoryByUserId(Long userId) {
        return bookingRepository.findHistoryByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingDetailDTO getBookingDetail(Long bookingId, Long userId) {
        Booking b = bookingRepository.findDetailByIdWithJoins(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        if (b.getUser() == null || b.getUser().getId() == null || !b.getUser().getId().equals(userId)) {
            throw new BookingAccessDeniedException();
        }

        BookingDetailDTO dto = new BookingDetailDTO();
        dto.setBookingId(b.getId());
        dto.setCustomerName(b.getUser().getFullName());
        dto.setEmail(b.getUser().getEmail());
        dto.setMovieTitle(b.getShowtime().getMovie().getTitle());
        dto.setRoomName(b.getShowtime().getRoom().getName());
        dto.setStartTime(b.getShowtime().getStartTime());
        dto.setEndTime(b.getShowtime().getEndTime());
        dto.setTotalAmount(b.getTotalAmount());
        dto.setStatus(b.getStatus());
        dto.setCreatedAt(b.getCreatedAt());

        
        java.util.List<String> seatNames = new java.util.ArrayList<>();
        if (b.getTickets() != null) {
            for (Ticket t : b.getTickets()) {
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
    public boolean canCancelBooking(Long bookingId, Long currentUserId) {
        Booking b = bookingRepository.findForCancel(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        if (!b.getUser().getId().equals(currentUserId)) {
            return false;
        }
        if (b.getStatus() != BookingStatus.CONFIRMED) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime limit = now.plusHours(24);
        return !b.getShowtime().getStartTime().isBefore(limit);
    }

    
    @Override
    @Transactional
    public void cancelBooking(Long bookingId, Long currentUserId) {
        Booking b = bookingRepository.findForCancel(bookingId)
                .orElseThrow(() -> new BookingCancelException("Không tìm thấy đơn đặt vé."));

        if (b.getUser() == null || b.getUser().getId() == null || !b.getUser().getId().equals(currentUserId)) {
            throw new BookingCancelException("Bạn không có quyền hủy đơn này.");
        }

        if (b.getStatus() == BookingStatus.CANCELLED) {
            throw new BookingCancelException("Đơn này đã bị hủy trước đó.");
        }

        if (b.getStatus() != BookingStatus.CONFIRMED) {
            throw new BookingCancelException("Đơn này đã bị hủy trước đó.");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime limit = now.plusHours(24);
        if (b.getShowtime() == null || b.getShowtime().getStartTime() == null || b.getShowtime().getStartTime().isBefore(limit)) {
            throw new BookingCancelException("Chỉ được hủy vé trước giờ chiếu ít nhất 24 giờ.");
        }

        b.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(b);

        
        ticketRepository.cancelTicketsByBookingId(bookingId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countAllBookings() {
        return bookingRepository.count();
    }
}
