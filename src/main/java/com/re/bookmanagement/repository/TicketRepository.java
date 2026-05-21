package com.re.bookmanagement.repository;

import com.re.bookmanagement.model.entity.Ticket;
import com.re.bookmanagement.model.entity.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.time.LocalDateTime;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByShowtimeIdAndStatus(Long showtimeId, TicketStatus status);

    boolean existsByShowtimeIdAndSeatIdAndStatus(Long showtimeId, Long seatId, TicketStatus status);

    List<Ticket> findByShowtimeIdAndSeatIdInAndStatus(Long showtimeId, Collection<Long> seatIds, TicketStatus status);

    long countByShowtimeIdAndStatus(Long showtimeId, TicketStatus status);

    
    @Modifying
    @Query("""
            UPDATE Ticket t
            SET t.status = com.re.bookmanagement.model.entity.TicketStatus.CANCELLED
            WHERE t.booking.id = :bookingId
            """)
    int cancelTicketsByBookingId(@Param("bookingId") Long bookingId);

    @Modifying
    @Query("""
            UPDATE Ticket t
            SET t.issuedAt = :issuedAt
            WHERE t.booking.id = :bookingId
              AND t.status = com.re.bookmanagement.model.entity.TicketStatus.ACTIVE
              AND t.issuedAt IS NULL
            """)
    int markIssuedAtByBookingId(@Param("bookingId") Long bookingId, @Param("issuedAt") LocalDateTime issuedAt);

    @Modifying
    @Query("""
            UPDATE Ticket t
            SET t.checkedInAt = :checkedInAt
            WHERE t.booking.id = :bookingId
              AND t.status = com.re.bookmanagement.model.entity.TicketStatus.ACTIVE
              AND t.checkedInAt IS NULL
            """)
    int markCheckedInAtByBookingId(@Param("bookingId") Long bookingId, @Param("checkedInAt") LocalDateTime checkedInAt);
}
