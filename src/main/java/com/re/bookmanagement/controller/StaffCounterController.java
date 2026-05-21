package com.re.bookmanagement.controller;

import com.re.bookmanagement.model.dto.CounterBookingDetailDTO;
import com.re.bookmanagement.service.StaffCounterService;
import com.re.bookmanagement.service.exception.BookingNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/staff/counter")
public class StaffCounterController {
    private final StaffCounterService staffCounterService;

    public StaffCounterController(StaffCounterService staffCounterService) {
        this.staffCounterService = staffCounterService;
    }

    @GetMapping
    public String index(@RequestParam(value = "q", required = false) String q, Model model) {
        model.addAttribute("q", q);
        return "staff/counter/index";
    }

    @GetMapping("/search")
    public String search(@RequestParam("q") String q, RedirectAttributes redirectAttributes) {
        if (q == null || q.isBlank()) {
            redirectAttributes.addFlashAttribute("searchEmpty", true);
            return "redirect:/staff/counter";
        }
        String trimmed = q.trim();
        try {
            long bookingId = Long.parseLong(trimmed.replace("#", ""));
            return "redirect:/staff/counter/bookings/" + bookingId;
        } catch (NumberFormatException e) {
            redirectAttributes.addFlashAttribute("searchInvalid", true);
            return "redirect:/staff/counter?q=" + trimmed;
        }
    }

    @GetMapping("/bookings/{bookingId}")
    public String detail(@PathVariable("bookingId") long bookingId,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        try {
            CounterBookingDetailDTO dto = staffCounterService.getBookingDetailForCounter(bookingId);
            model.addAttribute("booking", dto);
            return "staff/counter/detail";
        } catch (BookingNotFoundException e) {
            redirectAttributes.addFlashAttribute("bookingNotFound", true);
            return "redirect:/staff/counter";
        }
    }

    @PostMapping("/bookings/{bookingId}/issue")
    public String issue(@PathVariable("bookingId") long bookingId, RedirectAttributes redirectAttributes) {
        try {
            staffCounterService.markIssued(bookingId);
            redirectAttributes.addFlashAttribute("issuedOk", true);
        } catch (BookingNotFoundException e) {
            redirectAttributes.addFlashAttribute("bookingNotFound", true);
            return "redirect:/staff/counter";
        }
        return "redirect:/staff/counter/bookings/" + bookingId;
    }

    @PostMapping("/bookings/{bookingId}/checkin")
    public String checkin(@PathVariable("bookingId") long bookingId, RedirectAttributes redirectAttributes) {
        try {
            staffCounterService.markCheckedIn(bookingId);
            redirectAttributes.addFlashAttribute("checkedInOk", true);
        } catch (BookingNotFoundException e) {
            redirectAttributes.addFlashAttribute("bookingNotFound", true);
            return "redirect:/staff/counter";
        }
        return "redirect:/staff/counter/bookings/" + bookingId;
    }

    @GetMapping("/bookings/{bookingId}/print")
    public String print(@PathVariable("bookingId") long bookingId,
                        Model model,
                        RedirectAttributes redirectAttributes) {
        try {
            CounterBookingDetailDTO dto = staffCounterService.getBookingDetailForCounter(bookingId);
            model.addAttribute("booking", dto);
            return "staff/counter/print";
        } catch (BookingNotFoundException e) {
            redirectAttributes.addFlashAttribute("bookingNotFound", true);
            return "redirect:/staff/counter";
        }
    }
}

