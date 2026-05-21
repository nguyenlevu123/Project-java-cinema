package com.re.bookmanagement.repository;

import com.re.bookmanagement.model.entity.Genre;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GenreRepository extends JpaRepository<Genre, Long> {
}

