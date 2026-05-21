package com.re.bookmanagement.controller;

import com.re.bookmanagement.model.dto.SeatViewDTO;
import com.re.bookmanagement.model.dto.ShowtimeViewDTO;
import com.re.bookmanagement.model.entity.Showtime;
import com.re.bookmanagement.service.BookingService;
import com.re.bookmanagement.service.ShowtimeService;
import com.re.bookmanagement.service.StaffBookingService;
import com.re.bookmanagement.service.exception.ShowtimeNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/staff/showtimes")
public class StaffShowtimeController {
    private final ShowtimeService showtimeService;
    private final BookingService bookingService;
    private final StaffBookingService staffBookingService;

    public StaffShowtimeController(ShowtimeService showtimeService,
                                   BookingService bookingService,
                                   StaffBookingService staffBookingService) {
        this.showtimeService = showtimeService;
        this.bookingService = bookingService;
        this.staffBookingService = staffBookingService;
    }

    @GetMapping
    public String list(Model model) {
        List<ShowtimeViewDTO> showtimes = showtimeService.getAvailableShowtimesForCustomer();
        model.addAttribute("showtimes", showtimes);
        return "staff/showtimes/list";
    }

    @GetMapping("/{showtimeId}")
    public String detail(@PathVariable("showtimeId") long showtimeId,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        try {
            Showtime s = showtimeService.getShowtimeById(showtimeId);
            boolean soldOut = showtimeService.isSoldOut(showtimeId);
            model.addAttribute("showtime", s);
            model.addAttribute("soldOut", soldOut);
            return "staff/showtimes/detail";
        } catch (ShowtimeNotFoundException e) {
            redirectAttributes.addFlashAttribute("showtimeNotFound", true);
            return "redirect:/staff/showtimes";
        }
    }

    @GetMapping("/{showtimeId}/seats")
    public String seats(@PathVariable("showtimeId") long showtimeId,
                        Model model,
                        RedirectAttributes redirectAttributes) {
        try {
            Showtime s = showtimeService.getShowtimeById(showtimeId);
            List<SeatViewDTO> seats = bookingService.getSeatViewsForShowtime(showtimeId);
            long bookedSeatsCount = seats.stream().filter(SeatViewDTO::isBooked).count();
            model.addAttribute("showtime", s);
            model.addAttribute("seats", seats);
            model.addAttribute("bookedSeatsCount", bookedSeatsCount);
            model.addAttribute("availableSeatsCount", seats.size() - bookedSeatsCount);
            return "staff/showtimes/seats";
        } catch (ShowtimeNotFoundException e) {
            redirectAttributes.addFlashAttribute("showtimeNotFound", true);
            return "redirect:/staff/showtimes";
        }
    }

    @GetMapping("/{showtimeId}/bookings")
    public String bookings(@PathVariable("showtimeId") long showtimeId,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        try {
            Showtime s = showtimeService.getShowtimeById(showtimeId);
            var bookings = staffBookingService.getBookingsForShowtime(showtimeId);
            model.addAttribute("showtime", s);
            model.addAttribute("bookings", bookings);
            model.addAttribute("bookingCount", bookings.size());
            return "staff/showtimes/bookings";
        } catch (ShowtimeNotFoundException e) {
            redirectAttributes.addFlashAttribute("showtimeNotFound", true);
            return "redirect:/staff/showtimes";
        }
    }
}
