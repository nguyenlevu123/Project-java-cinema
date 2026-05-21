package com.re.bookmanagement.repository;

import com.re.bookmanagement.model.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, Long> {
}

