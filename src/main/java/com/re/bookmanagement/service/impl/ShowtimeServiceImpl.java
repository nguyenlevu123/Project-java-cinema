package com.re.bookmanagement.service.impl;

import com.re.bookmanagement.model.dto.ShowtimeGroupDTO;
import com.re.bookmanagement.model.dto.ShowtimeForm;
import com.re.bookmanagement.model.dto.ShowtimeTimeDTO;
import com.re.bookmanagement.model.dto.ShowtimeViewDTO;
import com.re.bookmanagement.model.entity.Movie;
import com.re.bookmanagement.model.entity.Room;
import com.re.bookmanagement.model.entity.Showtime;
import com.re.bookmanagement.model.entity.ShowtimeStatus;
import com.re.bookmanagement.model.entity.TicketStatus;
import com.re.bookmanagement.repository.MovieRepository;
import com.re.bookmanagement.repository.RoomRepository;
import com.re.bookmanagement.repository.SeatRepository;
import com.re.bookmanagement.repository.ShowtimeRepository;
import com.re.bookmanagement.repository.TicketRepository;
import com.re.bookmanagement.service.ShowtimeService;
import com.re.bookmanagement.service.exception.MovieNotFoundException;
import com.re.bookmanagement.service.exception.RoomNotFoundException;
import com.re.bookmanagement.service.exception.ShowtimeConflictException;
import com.re.bookmanagement.service.exception.ShowtimeNotFoundException;
import com.re.bookmanagement.service.exception.ShowtimeNotBookableException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ShowtimeServiceImpl implements ShowtimeService {
    private static final int CLEANUP_MINUTES = 15;

    private final ShowtimeRepository showtimeRepository;
    private final MovieRepository movieRepository;
    private final RoomRepository roomRepository;
    private final TicketRepository ticketRepository;
    private final SeatRepository seatRepository;

    public ShowtimeServiceImpl(ShowtimeRepository showtimeRepository,
                              MovieRepository movieRepository,
                              RoomRepository roomRepository,
                              TicketRepository ticketRepository,
                              SeatRepository seatRepository) {
        this.showtimeRepository = showtimeRepository;
        this.movieRepository = movieRepository;
        this.roomRepository = roomRepository;
        this.ticketRepository = ticketRepository;
        this.seatRepository = seatRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Showtime> getAllShowtimes() {
        return showtimeRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Showtime getShowtimeById(long id) {
        return showtimeRepository.findById(id).orElseThrow(() -> new ShowtimeNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public ShowtimeForm getShowtimeFormById(long id) {
        Showtime s = getShowtimeById(id);
        ShowtimeForm f = new ShowtimeForm();
        f.setId(s.getId());
        f.setMovieId(s.getMovie().getId());
        f.setRoomId(s.getRoom().getId());
        f.setStartTime(s.getStartTime());
        f.setEndTime(s.getEndTime());
        f.setStatus(s.getStatus());
        return f;
    }

    @Override
    @Transactional
    public Showtime create(ShowtimeForm form) {
        Showtime s = new Showtime();
        applyForm(s, form, null);
        return showtimeRepository.save(s);
    }

    @Override
    @Transactional
    public Showtime update(long id, ShowtimeForm form) {
        Showtime s = showtimeRepository.findById(id).orElseThrow(() -> new ShowtimeNotFoundException(id));
        applyForm(s, form, id);
        return showtimeRepository.save(s);
    }

    @Override
    @Transactional
    public void delete(long id) {
        if (!showtimeRepository.existsById(id)) {
            throw new ShowtimeNotFoundException(id);
        }
        showtimeRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    @Override
    public ShowtimeStatus[] getAllStatuses() {
        return ShowtimeStatus.values();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShowtimeViewDTO> getAvailableShowtimesForCustomer() {
        LocalDateTime now = LocalDateTime.now();
        List<Showtime> showtimes = showtimeRepository.findByStatusAndStartTimeAfterOrderByStartTimeAsc(ShowtimeStatus.SCHEDULED, now);

        List<ShowtimeViewDTO> result = new ArrayList<>(showtimes.size());
        for (Showtime s : showtimes) {
            boolean soldOut = isSoldOut(s.getId());
            result.add(new ShowtimeViewDTO(
                    s.getId(),
                    s.getMovie().getTitle(),
                    s.getMovie().getPosterUrl(),
                    s.getRoom().getName(),
                    s.getStartTime(),
                    s.getEndTime(),
                    s.getStatus(),
                    soldOut
            ));
        }
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShowtimeGroupDTO> getShowtimesByMovieAndDate(Long movieId, LocalDate date) {
        LocalDate selectedDate = date == null ? LocalDate.now() : date;
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dayStart = selectedDate.atStartOfDay();
        LocalDateTime dayEnd = selectedDate.plusDays(1).atStartOfDay();

        List<Showtime> showtimes = showtimeRepository.findCustomerShowtimesByMovieAndDate(
                movieId,
                dayStart,
                dayEnd,
                now
        );

        Map<String, List<ShowtimeTimeDTO>> grouped = new LinkedHashMap<>();
        for (Showtime s : showtimes) {
            String roomName = s.getRoom().getName();
            grouped.computeIfAbsent(roomName, key -> new ArrayList<>())
                    .add(new ShowtimeTimeDTO(
                            s.getId(),
                            s.getStartTime().toLocalTime(),
                            isSoldOutForLoadedShowtime(s)
                    ));
        }

        List<ShowtimeGroupDTO> result = new ArrayList<>(grouped.size());
        for (Map.Entry<String, List<ShowtimeTimeDTO>> entry : grouped.entrySet()) {
            result.add(new ShowtimeGroupDTO(entry.getKey(), entry.getValue()));
        }
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public ShowtimeViewDTO getShowtimeViewDetail(Long showtimeId) {
        Showtime s = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new ShowtimeNotFoundException(showtimeId));

        
        if (s.getStatus() != ShowtimeStatus.SCHEDULED) {
            throw new ShowtimeNotBookableException();
        }
        if (!s.getStartTime().isAfter(LocalDateTime.now())) {
            throw new ShowtimeNotBookableException();
        }

        boolean soldOut = isSoldOut(showtimeId);
        return new ShowtimeViewDTO(
                s.getId(),
                s.getMovie().getTitle(),
                s.getMovie().getPosterUrl(),
                s.getRoom().getName(),
                s.getStartTime(),
                s.getEndTime(),
                s.getStatus(),
                soldOut
        );
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isSoldOut(Long showtimeId) {
        Showtime s = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new ShowtimeNotFoundException(showtimeId));
        long totalSeats = seatRepository.countByRoomId(s.getRoom().getId());
        long activeTickets = ticketRepository.countByShowtimeIdAndStatus(showtimeId, TicketStatus.ACTIVE);
        return activeTickets >= totalSeats && totalSeats > 0;
    }

    private boolean isSoldOutForLoadedShowtime(Showtime showtime) {
        long totalSeats = seatRepository.countByRoomId(showtime.getRoom().getId());
        long activeTickets = ticketRepository.countByShowtimeIdAndStatus(showtime.getId(), TicketStatus.ACTIVE);
        return activeTickets >= totalSeats && totalSeats > 0;
    }

    private void applyForm(Showtime s, ShowtimeForm form, Long excludeId) {
        Movie movie = movieRepository.findById(form.getMovieId())
                .orElseThrow(() -> new MovieNotFoundException(form.getMovieId()));
        Room room = roomRepository.findById(form.getRoomId())
                .orElseThrow(() -> new RoomNotFoundException(form.getRoomId()));

        LocalDateTime start = form.getStartTime();
        LocalDateTime end = computeEndTime(start, movie.getDurationMinutes());

        
        ShowtimeStatus status = form.getStatus();
        if (status == ShowtimeStatus.SCHEDULED) {
            boolean conflict = showtimeRepository.existsRoomConflict(room.getId(), excludeId, start, end);
            if (conflict) {
                throw new ShowtimeConflictException();
            }
        }

        s.setMovie(movie);
        s.setRoom(room);
        s.setStartTime(start);
        s.setEndTime(end);
        s.setStatus(status);
    }

    private LocalDateTime computeEndTime(LocalDateTime startTime, int durationMinutes) {
        return startTime.plusMinutes((long) durationMinutes + CLEANUP_MINUTES);
    }

    @Override
    @Transactional(readOnly = true)
    public long countTodayShowtimes() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();
        return showtimeRepository.countShowtimesForDay(startOfDay, endOfDay);
    }
}
