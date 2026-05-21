package com.re.bookmanagement.controller;

import com.re.bookmanagement.model.dto.BookingForm;
import com.re.bookmanagement.model.dto.SeatViewDTO;
import com.re.bookmanagement.model.entity.Booking;
import com.re.bookmanagement.model.entity.Showtime;
import com.re.bookmanagement.service.BookingService;
import com.re.bookmanagement.service.exception.*;
import com.re.bookmanagement.web.SessionAuth;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/customer")
public class CustomerBookingController {
    private final BookingService bookingService;

    public CustomerBookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /**
     * Hiển thị trang chọn ghế ngồi cho buổi chiếu, kiểm tra tình trạng buổi chiếu trước khi cho phép chọn.
     */
    @GetMapping("/bookings/select-seats/{showtimeId}")
    public String selectSeats(@PathVariable("showtimeId") long showtimeId,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        try {
            Showtime showtime = bookingService.getValidShowtimeForBooking(showtimeId);
            List<SeatViewDTO> seats = bookingService.getSeatViewsForShowtime(showtimeId);

            BookingForm f;
            if (model.containsAttribute("bookingForm")) {
                Object existing = model.asMap().get("bookingForm");
                f = (existing instanceof BookingForm) ? (BookingForm) existing : new BookingForm();
            } else {
                f = new BookingForm();
            }
            f.setShowtimeId(showtimeId);
            model.addAttribute("bookingForm", f);

            model.addAttribute("showtime", showtime);
            model.addAttribute("seats", seats);
            return "customer/bookings/seats";
        } catch (ShowtimeSoldOutException e) {
            redirectAttributes.addFlashAttribute("showtimeSoldOut", true);
            return "redirect:/customer/movies";
        } catch (ShowtimeNotFoundException | ShowtimeNotBookableException e) {
            redirectAttributes.addFlashAttribute("showtimeNotAvailable", true);
            return "redirect:/customer/movies";
        }
    }

    /**
     * Hiển thị trang xác nhận đặt vé với danh sách ghế đã chọn và tổng tiền thanh toán.
     */
    @PostMapping("/bookings/confirm")
    public String confirm(@Valid @ModelAttribute("bookingForm") BookingForm form,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.bookingForm", bindingResult);
            redirectAttributes.addFlashAttribute("bookingForm", form);
            return "redirect:/customer/bookings/select-seats/" + form.getShowtimeId();
        }

        try {
            Showtime showtime = bookingService.getValidShowtimeForBooking(form.getShowtimeId());
            List<SeatViewDTO> selectedSeats = bookingService.getSelectedSeatsForConfirm(form.getShowtimeId(), form.getSeatIds());
            long total = bookingService.calculateTotalAmount(form.getShowtimeId(), selectedSeats.size());

            model.addAttribute("showtime", showtime);
            model.addAttribute("selectedSeats", selectedSeats);
            model.addAttribute("totalAmount", total);
            return "customer/bookings/confirm";
        } catch (ShowtimeSoldOutException e) {
            bindingResult.reject("booking.soldOut", "Showtime is sold out.");
        } catch (SeatAlreadyBookedException e) {
            bindingResult.reject("booking.seatBooked", "One or more selected seats have been booked. Please choose again.");
        } catch (InvalidSeatSelectionException | SeatNotFoundException e) {
            bindingResult.reject("booking.invalidSeat", "Invalid seat selection. Please choose again.");
        } catch (ShowtimeNotFoundException | ShowtimeNotBookableException e) {
            bindingResult.reject("booking.invalidShowtime", "Showtime is not available for booking.");
        }

        redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.bookingForm", bindingResult);
        redirectAttributes.addFlashAttribute("bookingForm", form);
        return "redirect:/customer/bookings/select-seats/" + form.getShowtimeId();
    }

    /**
     * Xử lý tạo đơn đặt vé sau khi khách hàng xác nhận (kiểm tra ghế trống và tình trạng buổi chiếu).
     */
    @PostMapping("/bookings/create")
    public String create(@Valid @ModelAttribute("bookingForm") BookingForm form,
                         BindingResult bindingResult,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.bookingForm", bindingResult);
            redirectAttributes.addFlashAttribute("bookingForm", form);
            return "redirect:/customer/bookings/select-seats/" + form.getShowtimeId();
        }

        Long userId = SessionAuth.getUserId(session);
        try {
            Booking booking = bookingService.createBooking(userId, form);
            return "redirect:/customer/bookings/success/" + booking.getId();
        } catch (ShowtimeSoldOutException e) {
            bindingResult.reject("booking.soldOut", "Showtime is sold out.");
        } catch (SeatAlreadyBookedException e) {
            bindingResult.reject("booking.seatBooked", "One or more selected seats have been booked. Please choose again.");
        } catch (InvalidSeatSelectionException | SeatNotFoundException e) {
            bindingResult.reject("booking.invalidSeat", "Invalid seat selection. Please choose again.");
        } catch (ShowtimeNotFoundException | ShowtimeNotBookableException e) {
            bindingResult.reject("booking.invalidShowtime", "Showtime is not available for booking.");
        }

        redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.bookingForm", bindingResult);
        redirectAttributes.addFlashAttribute("bookingForm", form);
        return "redirect:/customer/bookings/select-seats/" + form.getShowtimeId();
    }

    /**
     * Hiển thị trang thông báo đặt vé thành công với thông tin chi tiết đơn hàng.
     */
    @GetMapping("/bookings/success/{bookingId}")
    public String success(@PathVariable("bookingId") long bookingId, Model model, RedirectAttributes redirectAttributes) {
        try {
            Booking booking = bookingService.getBookingWithShowtime(bookingId);
            model.addAttribute("booking", booking);
            return "customer/bookings/success";
        } catch (BookingNotFoundException e) {
            redirectAttributes.addFlashAttribute("bookingNotFound", true);
            return "redirect:/customer/movies";
        }
    }
}
