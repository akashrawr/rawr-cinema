package com.rawr.cinema.controller;

import com.rawr.cinema.entity.Booking;
import com.rawr.cinema.entity.Show;
import com.rawr.cinema.service.BookingService;
import com.rawr.cinema.service.ShowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/admin/bookings")
public class BookingController {
    
    @Autowired
    private BookingService bookingService;
    
    @Autowired
    private ShowService showService;
    
    @GetMapping
    public String listBookings(Model model) {
        model.addAttribute("bookings", bookingService.getAllBookings());
        model.addAttribute("totalBookings", bookingService.getTotalBookingsCount());
        model.addAttribute("pendingBookings", bookingService.getPendingBookingsCount());
        model.addAttribute("confirmedBookings", bookingService.getConfirmedBookingsCount());
        model.addAttribute("cancelledBookings", bookingService.getCancelledBookingsCount());
        model.addAttribute("todayBookings", bookingService.getTodayBookingsCount());
        return "admin/bookings/list";
    }
    
    @GetMapping("/view/{id}")
    public String viewBooking(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Booking> booking = bookingService.getBookingById(id);
        if (booking.isPresent()) {
            model.addAttribute("booking", booking.get());
            return "admin/bookings/view";
        } else {
            redirectAttributes.addFlashAttribute("error", "Booking not found");
            return "redirect:/admin/bookings";
        }
    }
    
    @PostMapping("/confirm/{id}")
    public String confirmBooking(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            bookingService.confirmBooking(id);
            redirectAttributes.addFlashAttribute("success", "Booking confirmed successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to confirm booking: " + e.getMessage());
        }
        return "redirect:/admin/bookings";
    }
    
    @PostMapping("/cancel/{id}")
    public String cancelBooking(@PathVariable Long id, 
                               @RequestParam(required = false) String reason,
                               RedirectAttributes redirectAttributes) {
        try {
            bookingService.cancelBooking(id, reason != null ? reason : "Cancelled by admin");
            redirectAttributes.addFlashAttribute("success", "Booking cancelled successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to cancel booking: " + e.getMessage());
        }
        return "redirect:/admin/bookings";
    }
    
    @GetMapping("/create")
    public String showCreateBookingForm(Model model) {
        model.addAttribute("booking", new Booking());
        model.addAttribute("shows", showService.getUpcomingShows());
        return "admin/bookings/create";
    }
    
// Update the createBooking method:

@PostMapping("/create")
public String createBooking(@ModelAttribute Booking booking,
                          @RequestParam Long showId,
                          @RequestParam String selectedSeats,
                          RedirectAttributes redirectAttributes) {
    try {
        Optional<Show> showOpt = showService.getShowById(showId);
        if (showOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Show not found");
            return "redirect:/admin/bookings/create";
        }
        
        Show show = showOpt.get();
        Booking createdBooking = bookingService.createBooking(booking, show, selectedSeats);
        
        redirectAttributes.addFlashAttribute("success", 
            "Booking created successfully! Reference: " + createdBooking.getBookingReference());
        return "redirect:/admin/bookings";
        
    } catch (Exception e) {
        redirectAttributes.addFlashAttribute("error", "Failed to create booking: " + e.getMessage());
        return "redirect:/admin/bookings/create";
    }
}

@GetMapping("/show/{showId}/seats")
@ResponseBody
public Map<String, Object> getShowSeats(@PathVariable Long showId) {
    try {
        Optional<Show> showOpt = showService.getShowById(showId);
        if (showOpt.isEmpty()) {
            return Map.of("error", "Show not found");
        }
        
        Show show = showOpt.get();
        List<String> bookedSeats = bookingService.getBookedSeatsForShow(showId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("show", show);
        response.put("hall", show.getCinemaHall());
        response.put("bookedSeats", bookedSeats);
        response.put("availableSeats", show.getAvailableSeats());
        response.put("ticketPrice", show.getTicketPrice());
        
        return response;
    } catch (Exception e) {
        return Map.of("error", e.getMessage());
    }
}
}