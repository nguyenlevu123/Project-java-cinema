package com.re.bookmanagement.controller;

import com.re.bookmanagement.model.dto.BookingDetailDTO;
import com.re.bookmanagement.model.dto.BookingHistoryDTO;
import com.re.bookmanagement.service.BookingService;
import com.re.bookmanagement.service.exception.BookingAccessDeniedException;
import com.re.bookmanagement.service.exception.BookingCancelException;
import com.re.bookmanagement.service.exception.BookingNotFoundException;
import com.re.bookmanagement.web.SessionAuth;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/customer/bookings")
public class CustomerBookingHistoryController {
    private final BookingService bookingService;

    public CustomerBookingHistoryController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /**
     * Hiển thị lịch sử đặt vé của khách hàng hiện tại, kèm theo danh sách đơn vé có thể hủy.
     */
    @GetMapping("/history")
    public String history(HttpSession session, Model model) {
        Long userId = SessionAuth.getUserId(session);
        List<BookingHistoryDTO> items = bookingService.getBookingHistoryByUserId(userId);
        model.addAttribute("items", items);
        Set<Long> cancelableIds = new HashSet<>();
        for (BookingHistoryDTO b : items) {
            if (bookingService.canCancelBooking(b.getBookingId(), userId)) {
                cancelableIds.add(b.getBookingId());
            }
        }
        model.addAttribute("cancelableIds", cancelableIds);
        return "customer/bookings/history";
    }

    /**
     * Hiển thị chi tiết một đơn đặt vé, kiểm tra quyền truy cập của người dùng hiện tại.
     */
    @GetMapping("/{bookingId}")
    public String detail(@PathVariable("bookingId") long bookingId,
                         HttpSession session,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        Long userId = SessionAuth.getUserId(session);
        try {
            BookingDetailDTO dto = bookingService.getBookingDetail(bookingId, userId);
            model.addAttribute("booking", dto);
            model.addAttribute("canCancel", bookingService.canCancelBooking(bookingId, userId));
            return "customer/bookings/detail";
        } catch (BookingAccessDeniedException e) {
            return "redirect:/access-denied";
        } catch (BookingNotFoundException e) {
            redirectAttributes.addFlashAttribute("bookingNotFound", true);
            return "redirect:/customer/bookings/history";
        }
    }

    
    /**
     * Xử lý yêu cầu hủy đặt vé của khách hàng theo ID đơn hàng.
     */
    @PostMapping("/{bookingId}/cancel")
    public String cancel(@PathVariable("bookingId") long bookingId,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        Long userId = SessionAuth.getUserId(session);
        try {
            bookingService.cancelBooking(bookingId, userId);
            redirectAttributes.addFlashAttribute("cancelSuccess", true);
            return "redirect:/customer/bookings/history";
        } catch (BookingCancelException e) {
            redirectAttributes.addFlashAttribute("cancelError", e.getMessage());
            return "redirect:/customer/bookings/" + bookingId;
        }
    }
}
