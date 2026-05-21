package com.re.bookmanagement.service;

import com.re.bookmanagement.model.dto.ShowtimeGroupDTO;
import com.re.bookmanagement.model.dto.ShowtimeForm;
import com.re.bookmanagement.model.dto.ShowtimeViewDTO;
import com.re.bookmanagement.model.entity.Movie;
import com.re.bookmanagement.model.entity.Room;
import com.re.bookmanagement.model.entity.Showtime;
import com.re.bookmanagement.model.entity.ShowtimeStatus;

import java.time.LocalDate;
import java.util.List;

public interface ShowtimeService {
    List<Showtime> getAllShowtimes();

    Showtime getShowtimeById(long id);

    ShowtimeForm getShowtimeFormById(long id);

    Showtime create(ShowtimeForm form);

    Showtime update(long id, ShowtimeForm form);

    void delete(long id);

    List<Movie> getAllMovies();

    List<Room> getAllRooms();

    ShowtimeStatus[] getAllStatuses();

    
    List<ShowtimeViewDTO> getAvailableShowtimesForCustomer();

    List<ShowtimeGroupDTO> getShowtimesByMovieAndDate(Long movieId, LocalDate date);

    ShowtimeViewDTO getShowtimeViewDetail(Long showtimeId);

    boolean isSoldOut(Long showtimeId);

    long countTodayShowtimes();
}
