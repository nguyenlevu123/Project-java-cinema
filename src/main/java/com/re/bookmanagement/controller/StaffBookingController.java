package com.re.bookmanagement.controller;

import com.re.bookmanagement.model.dto.BookingDetailDTO;
import com.re.bookmanagement.service.StaffBookingService;
import com.re.bookmanagement.service.exception.BookingCancelException;
import com.re.bookmanagement.service.exception.BookingNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/staff/bookings")
public class StaffBookingController {
    private final StaffBookingService staffBookingService;

    public StaffBookingController(StaffBookingService staffBookingService) {
        this.staffBookingService = staffBookingService;
    }

    @GetMapping("/{bookingId}")
    public String detail(@PathVariable("bookingId") long bookingId,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        try {
            BookingDetailDTO dto = staffBookingService.getBookingDetailForStaff(bookingId);
            model.addAttribute("booking", dto);
            model.addAttribute("canCancel", staffBookingService.canCancelAsStaff(bookingId));
            return "staff/bookings/detail";
        } catch (BookingNotFoundException e) {
            redirectAttributes.addFlashAttribute("bookingNotFound", true);
            return "redirect:/staff/showtimes";
        }
    }

    @PostMapping("/{bookingId}/cancel")
    public String cancel(@PathVariable("bookingId") long bookingId,
                         RedirectAttributes redirectAttributes) {
        try {
            staffBookingService.cancelAsStaff(bookingId);
            redirectAttributes.addFlashAttribute("bookingCancelled", true);
        } catch (BookingCancelException e) {
            redirectAttributes.addFlashAttribute("cancelError", e.getMessage());
        } catch (BookingNotFoundException e) {
            redirectAttributes.addFlashAttribute("bookingNotFound", true);
            return "redirect:/staff/showtimes";
        }
        return "redirect:/staff/bookings/" + bookingId;
    }
}

