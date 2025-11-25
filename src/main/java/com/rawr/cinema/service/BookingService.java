package com.rawr.cinema.service;

import com.rawr.cinema.entity.Booking;
import com.rawr.cinema.entity.BookingItem;
import com.rawr.cinema.entity.Show;
import com.rawr.cinema.repository.BookingRepository;
import com.rawr.cinema.repository.BookingItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookingService {
    
    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private BookingItemRepository bookingItemRepository;
    
    @Autowired
    private ShowService showService; 
    
    @Autowired
    private EmailService emailService;
    
    public List<Booking> getAllBookings() {
        return bookingRepository.findAllByOrderByCreatedAtDesc();
    }
    
    public Optional<Booking> getBookingById(Long id) {
        return bookingRepository.findById(id);
    }
    
    public long getTotalBookingsCount() {
        return bookingRepository.count();
    }
    
    public long getPendingBookingsCount() {
        return bookingRepository.countByStatus(Booking.BookingStatus.PENDING);
    }
    
    public long getConfirmedBookingsCount() {
        return bookingRepository.countByStatus(Booking.BookingStatus.CONFIRMED);
    }
    
    public long getCancelledBookingsCount() {
        return bookingRepository.countByStatus(Booking.BookingStatus.CANCELLED);
    }
    
    public long getTodayBookingsCount() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().plusDays(1).atStartOfDay();
        return bookingRepository.countByCreatedAtBetween(startOfDay, endOfDay);
    }
    
    public List<Booking> getBookingsByShow(Long showId) {
        return bookingRepository.findByShowIdOrderByCreatedAtDesc(showId);
    }
    
    public List<String> getBookedSeatsForShow(Long showId) {
        return bookingItemRepository.findBookedSeatsByShowId(showId);
    }
    

    // Update the createBooking method to accept selected seats:

public Booking createBooking(Booking booking, Show show, String selectedSeatsStr) throws Exception {
    List<String> selectedSeatsList = Arrays.asList(selectedSeatsStr.split(","));
    int numberOfSeats = selectedSeatsList.size();
    
    // Check if show has enough available seats
    if (show.getAvailableSeats() < numberOfSeats) {
        throw new Exception("Not enough seats available. Only " + show.getAvailableSeats() + " seats left.");
    }
    
    // Check if any selected seats are already booked
    List<String> bookedSeats = getBookedSeatsForShow(show.getId());
    List<String> conflictingSeats = selectedSeatsList.stream()
        .filter(bookedSeats::contains)
        .collect(Collectors.toList());
    
    if (!conflictingSeats.isEmpty()) {
        throw new Exception("The following seats are already booked: " + String.join(", ", conflictingSeats));
    }
    
    // Generate booking reference
    booking.setBookingReference(generateBookingReference());
    booking.setShow(show);
    booking.setStatus(Booking.BookingStatus.PENDING);
    booking.setCreatedAt(LocalDateTime.now());
    
    // Calculate total amount
    BigDecimal totalAmount = show.getTicketPrice().multiply(new BigDecimal(numberOfSeats));
    booking.setTotalAmount(totalAmount);
    
    // Save booking first
    Booking savedBooking = bookingRepository.save(booking);
    
    // Create booking items for selected seats
    List<BookingItem> bookingItems = new ArrayList<>();
    
    for (String seatNumber : selectedSeatsList) {
        BookingItem item = new BookingItem();
        item.setBooking(savedBooking);
        item.setSeatNumber(seatNumber);
        item.setPrice(show.getTicketPrice());
        item.setSeatType("REGULAR");
        
        BookingItem savedItem = bookingItemRepository.save(item);
        bookingItems.add(savedItem);
    }
    
    // Set booking items to the booking
    savedBooking.setBookingItems(bookingItems);
    
    // Update show available seats
    show.setAvailableSeats(show.getAvailableSeats() - numberOfSeats);
    showService.updateShow(show.getId(), show);
    
    // Send booking confirmation email
    try {
        emailService.sendBookingConfirmation(savedBooking);
        System.out.println("✅ Booking confirmation email sent to: " + savedBooking.getEmail());
    } catch (Exception e) {
        System.err.println("❌ Failed to send booking confirmation email: " + e.getMessage());
        e.printStackTrace();
    }
    
    return savedBooking;
}
    
    public void confirmBooking(Long bookingId) throws Exception {
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new Exception("Booking not found"));
        
        if (booking.getStatus() != Booking.BookingStatus.PENDING) {
            throw new Exception("Only pending bookings can be confirmed");
        }
        
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        Booking confirmedBooking = bookingRepository.save(booking);
        
        // Send confirmation email when admin confirms booking
        try {
            emailService.sendBookingConfirmation(confirmedBooking);
            System.out.println("✅ Booking confirmation email sent for booking: " + confirmedBooking.getBookingReference());
        } catch (Exception e) {
            System.err.println("❌ Failed to send confirmation email: " + e.getMessage());
            e.printStackTrace();
            // Don't throw exception as confirmation was successful
        }
    }
    
    public void cancelBooking(Long bookingId, String reason) throws Exception {
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new Exception("Booking not found"));
        
        if (booking.getStatus() == Booking.BookingStatus.CANCELLED) {
            throw new Exception("Booking is already cancelled");
        }
        
        booking.setStatus(Booking.BookingStatus.CANCELLED);
        
        // Return seats to show
        Show show = booking.getShow();
        int seatsToReturn = booking.getBookingItems() != null ? booking.getBookingItems().size() : 1;
        show.setAvailableSeats(show.getAvailableSeats() + seatsToReturn);
        
        // Save booking and show
        Booking cancelledBooking = bookingRepository.save(booking);
        showService.updateShow(show.getId(), show);
        
        // Send cancellation email
        try {
            emailService.sendBookingCancellation(cancelledBooking, reason != null ? reason : "Cancelled by admin");
            System.out.println("✅ Booking cancellation email sent for booking: " + cancelledBooking.getBookingReference());
        } catch (Exception e) {
            System.err.println("❌ Failed to send cancellation email: " + e.getMessage());
            e.printStackTrace();
            // Don't throw exception as cancellation was successful
        }
    }
    
    private String generateBookingReference() {
        return "BK" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }
}