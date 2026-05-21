package com.re.bookmanagement.repository;

import com.re.bookmanagement.model.entity.Showtime;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {
    @Override
    @EntityGraph(attributePaths = {"movie", "room"})
    List<Showtime> findAll();

    @Override
    @EntityGraph(attributePaths = {"movie", "room"})
    Optional<Showtime> findById(Long id);

    @Query("""
            SELECT COUNT(s) > 0
            FROM Showtime s
            WHERE s.room.id = :roomId
              AND s.status = com.re.bookmanagement.model.entity.ShowtimeStatus.SCHEDULED
              AND (:excludeId IS NULL OR s.id <> :excludeId)
              AND :newStart < s.endTime
              AND :newEnd > s.startTime
            """)
    boolean existsRoomConflict(
            @Param("roomId") Long roomId,
            @Param("excludeId") Long excludeId,
            @Param("newStart") LocalDateTime newStart,
            @Param("newEnd") LocalDateTime newEnd
    );

    @EntityGraph(attributePaths = {"movie", "room"})
    @Query("""
            SELECT s
            FROM Showtime s
            WHERE s.status = com.re.bookmanagement.model.entity.ShowtimeStatus.SCHEDULED
              AND s.startTime > :now
            ORDER BY s.startTime ASC
            """)
    List<Showtime> findAvailableForBooking(@Param("now") LocalDateTime now);

    @EntityGraph(attributePaths = {"movie", "room"})
    List<Showtime> findByStatusAndStartTimeAfterOrderByStartTimeAsc(
            com.re.bookmanagement.model.entity.ShowtimeStatus status,
            LocalDateTime startTime
    );

    @Query("""
            SELECT s
            FROM Showtime s
            JOIN FETCH s.movie m
            JOIN FETCH s.room r
            WHERE m.id = :movieId
              AND m.status = com.re.bookmanagement.model.entity.MovieStatus.ACTIVE
              AND s.status = com.re.bookmanagement.model.entity.ShowtimeStatus.SCHEDULED
              AND s.startTime >= :dayStart
              AND s.startTime < :dayEnd
              AND s.startTime > :now
            ORDER BY r.name ASC, s.startTime ASC
            """)
    List<Showtime> findCustomerShowtimesByMovieAndDate(
            @Param("movieId") Long movieId,
            @Param("dayStart") LocalDateTime dayStart,
            @Param("dayEnd") LocalDateTime dayEnd,
            @Param("now") LocalDateTime now
    );

    @Query("""
            SELECT COUNT(s)
            FROM Showtime s
            WHERE s.startTime >= :dayStart
              AND s.startTime < :dayEnd
            """)
    long countShowtimesForDay(@Param("dayStart") LocalDateTime dayStart, @Param("dayEnd") LocalDateTime dayEnd);
}
