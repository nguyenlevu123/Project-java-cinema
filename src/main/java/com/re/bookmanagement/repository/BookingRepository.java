package com.re.bookmanagement.repository;

import com.re.bookmanagement.model.dto.BookingHistoryDTO;
import com.re.bookmanagement.model.dto.StaffBookingRowDTO;
import com.re.bookmanagement.model.entity.Booking;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    @EntityGraph(attributePaths = {"showtime", "showtime.movie", "showtime.room"})
    Optional<Booking> findWithShowtimeById(Long id);

    @Query("""
            SELECT new com.re.bookmanagement.model.dto.BookingHistoryDTO(
                b.id,
                m.title,
                r.name,
                s.startTime,
                b.totalAmount,
                b.status,
                b.createdAt,
                COUNT(t)
            )
            FROM Booking b
            JOIN b.showtime s
            JOIN s.movie m
            JOIN s.room r
            LEFT JOIN Ticket t ON t.booking.id = b.id
            WHERE b.user.id = :userId
            GROUP BY b.id, m.title, r.name, s.startTime, b.totalAmount, b.status, b.createdAt
            ORDER BY b.createdAt DESC
            """)
    List<BookingHistoryDTO> findHistoryByUserId(@Param("userId") Long userId);

    @Query("""
            SELECT DISTINCT b
            FROM Booking b
            JOIN FETCH b.user u
            JOIN FETCH b.showtime s
            JOIN FETCH s.movie m
            JOIN FETCH s.room r
            LEFT JOIN FETCH b.tickets t
            LEFT JOIN FETCH t.seat seat
            WHERE b.id = :bookingId
            """)
    Optional<Booking> findDetailByIdWithJoins(@Param("bookingId") Long bookingId);

    
    @Query("""
            SELECT DISTINCT b
            FROM Booking b
            JOIN FETCH b.user u
            JOIN FETCH b.showtime s
            LEFT JOIN FETCH b.tickets t
            WHERE b.id = :bookingId
            """)
    Optional<Booking> findForCancel(@Param("bookingId") Long bookingId);

    @Query("""
            SELECT new com.re.bookmanagement.model.dto.StaffBookingRowDTO(
                b.id,
                u.fullName,
                u.email,
                b.totalAmount,
                b.status,
                b.createdAt,
                COUNT(t)
            )
            FROM Booking b
            JOIN b.user u
            LEFT JOIN Ticket t ON t.booking.id = b.id
            WHERE b.showtime.id = :showtimeId
            GROUP BY b.id, u.fullName, u.email, b.totalAmount, b.status, b.createdAt
            ORDER BY b.createdAt DESC
            """)
    java.util.List<StaffBookingRowDTO> findStaffBookingsByShowtimeId(@Param("showtimeId") Long showtimeId);

    boolean existsByUserId(Long userId);
}
