package com.re.bookmanagement.repository;

import com.re.bookmanagement.model.entity.Movie;
import com.re.bookmanagement.model.entity.MovieStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    @Override
    @EntityGraph(attributePaths = "genres")
    List<Movie> findAll();

    @Override
    @EntityGraph(attributePaths = "genres")
    Optional<Movie> findById(Long id);

    @EntityGraph(attributePaths = "genres")
    List<Movie> findByStatusOrderByReleaseDateDescTitleAsc(MovieStatus status);

    @EntityGraph(attributePaths = "genres")
    Optional<Movie> findByIdAndStatus(Long id, MovieStatus status);

    long countByStatus(MovieStatus status);

    long countByStatusAndReleaseDateAfter(MovieStatus status, LocalDate date);

    @org.springframework.data.jpa.repository.Query("""
            SELECT COUNT(m) FROM Movie m
            WHERE m.status = :status
              AND (m.releaseDate IS NULL OR m.releaseDate <= :date)
            """)
    long countByStatusAndReleaseDateBeforeOrNull(@org.springframework.data.repository.query.Param("status") MovieStatus status, @org.springframework.data.repository.query.Param("date") LocalDate date);

    @EntityGraph(attributePaths = "genres")
    @org.springframework.data.jpa.repository.Query("""
            SELECT DISTINCT m FROM Movie m
            LEFT JOIN m.genres g
            WHERE (:q IS NULL OR :q = '' OR LOWER(m.title) LIKE LOWER(CONCAT('%', :q, '%')))
              AND (:genreId IS NULL OR g.id = :genreId)
              AND (:status IS NULL OR m.status = :status)
            ORDER BY m.id DESC
            """)
    List<Movie> searchMovies(@org.springframework.data.repository.query.Param("q") String q, @org.springframework.data.repository.query.Param("genreId") Long genreId, @org.springframework.data.repository.query.Param("status") MovieStatus status);
}
