package com.rawr.cinema.service;

import com.rawr.cinema.entity.Show;
import com.rawr.cinema.entity.Movie;
import com.rawr.cinema.entity.CinemaHall;
import com.rawr.cinema.entity.Booking;
import com.rawr.cinema.repository.ShowRepository;
import com.rawr.cinema.repository.MovieRepository;
import com.rawr.cinema.repository.CinemaHallRepository;
import com.rawr.cinema.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ShowService {
    
    @Autowired
    private ShowRepository showRepository;
    
    @Autowired
    private MovieRepository movieRepository;
    
    @Autowired
    private CinemaHallRepository cinemaHallRepository;
    
    @Autowired
    private BookingRepository bookingRepository;
    
    public List<Show> getAllShows() {
        return showRepository.findAll();
    }
    
    public List<Show> getActiveShows() {
        return showRepository.findByIsActiveTrueOrderByShowDateAscStartTimeAsc();
    }
    
    public List<Show> getUpcomingShows() {
        return showRepository.findUpcomingShows(LocalDate.now());
    }
    
    public Optional<Show> getShowById(Long id) {
        return showRepository.findById(id);
    }
    
    public Show saveShow(Show show) throws Exception {
        // Validate show timing conflicts
        validateShowTiming(show);
        return showRepository.save(show);
    }
    
    public Show createShow(Show show) throws Exception {
        // Validate required fields
        if (show.getMovie() == null) {
            throw new Exception("Movie is required");
        }
        if (show.getCinemaHall() == null) {
            throw new Exception("Cinema Hall is required");
        }
        if (show.getShowDate() == null) {
            throw new Exception("Show date is required");
        }
        if (show.getStartTime() == null) {
            throw new Exception("Start time is required");
        }
        if (show.getBasePrice() == null) {
            throw new Exception("Base price is required");
        }
        if (show.getTicketPrice() == null) {
            throw new Exception("Ticket price is required");
        }
        
        // Ensure available_seats is set
        if (show.getAvailableSeats() == null) {
            show.setAvailableSeats(show.getCinemaHall().getTotalSeats());
        }
        
        // Calculate end time if not set
        if (show.getEndTime() == null && show.getMovie().getRuntimeMinutes() != null) {
            LocalTime endTime = show.getStartTime().plusMinutes(show.getMovie().getRuntimeMinutes());
            show.setEndTime(endTime);
        }
        
        // Check for conflicting shows
        List<Show> conflictingShows = showRepository.findConflictingShows(
            show.getCinemaHall().getId(),
            show.getShowDate(),
            show.getStartTime(),
            show.getEndTime()
        );
        
        if (!conflictingShows.isEmpty()) {
            throw new Exception("Show time conflicts with existing show in the same hall");
        }
        
        return showRepository.save(show);
    }
    
    public Show updateShow(Long id, Show showDetails) throws Exception {
        Optional<Show> existingShow = showRepository.findById(id);
        if (existingShow.isEmpty()) {
            throw new Exception("Show not found");
        }
        
        Show show = existingShow.get();
        
        // Update basic fields
        show.setMovie(showDetails.getMovie());
        show.setCinemaHall(showDetails.getCinemaHall());
        show.setShowDate(showDetails.getShowDate());
        show.setStartTime(showDetails.getStartTime());
        show.setEndTime(showDetails.getEndTime());
        show.setBasePrice(showDetails.getBasePrice());
        show.setTicketPrice(showDetails.getTicketPrice());
        show.setIsActive(showDetails.getIsActive());
        
        // Update available seats if provided
        if (showDetails.getAvailableSeats() != null) {
            show.setAvailableSeats(showDetails.getAvailableSeats());
        }
        
        // Recalculate end time if needed
        if (show.getMovie() != null && show.getMovie().getRuntimeMinutes() != null) {
            LocalTime endTime = show.getStartTime().plusMinutes(show.getMovie().getRuntimeMinutes());
            show.setEndTime(endTime);
        }
        
        return saveShow(show);
    }
    
    public void deleteShow(Long id) throws Exception {
        Optional<Show> showOptional = showRepository.findById(id);
        if (showOptional.isEmpty()) {
            throw new Exception("Show not found");
        }
        
        Show show = showOptional.get();
        
        // Check for existing bookings before deletion
        if (hasActiveBookings(show)) {
            // Soft delete - just mark as inactive if there are bookings
            show.setIsActive(false);
            show.setIsDeleted(true);
            show.setDeletionReason("Deactivated due to existing bookings");
            showRepository.save(show);
            throw new Exception("Show has active bookings and has been deactivated instead of deleted");
        } else {
            // Soft delete approach - mark as deleted
            show.setIsDeleted(true);
            show.setIsActive(false);
            show.setDeletionReason("Deleted by admin");
            showRepository.save(show);
        }
    }
    
    public void hardDeleteShow(Long id) throws Exception {
        Optional<Show> showOptional = showRepository.findById(id);
        if (showOptional.isEmpty()) {
            throw new Exception("Show not found");
        }
        
        Show show = showOptional.get();
        
        // Check for bookings
        if (hasAnyBookings(show)) {
            throw new Exception("Cannot permanently delete show with existing bookings");
        }
        
        // Hard delete
        showRepository.deleteById(id);
    }
    
    public long getActiveShowsCount() {
        return showRepository.countActiveShows();
    }
    
    public List<Movie> getAllActiveMovies() {
        return movieRepository.findAll(); // You may want to add isActive filter if Movie entity has it
    }
    
    public List<CinemaHall> getAllActiveHalls() {
        return cinemaHallRepository.findByIsActiveTrue();
    }
    
    /**
     * Check if a show has active bookings (confirmed or pending)
     */
    private boolean hasActiveBookings(Show show) {
        return bookingRepository.existsByShowIdAndStatusIn(
            show.getId(), 
            List.of(Booking.BookingStatus.CONFIRMED, Booking.BookingStatus.PENDING)
        );
    }
    
    /**
     * Check if a show has any bookings at all (including cancelled)
     */
    private boolean hasAnyBookings(Show show) {
        return bookingRepository.existsByShowId(show.getId());
    }
    
    /**
     * Get booking statistics for a show
     */
    public ShowBookingStats getShowBookingStats(Long showId) {
        Optional<Show> showOptional = showRepository.findById(showId);
        if (showOptional.isEmpty()) {
            return null;
        }
        
        Show show = showOptional.get();
        long totalBookings = bookingRepository.countByShowId(showId);
        long confirmedBookings = bookingRepository.countByShowIdAndStatus(showId, Booking.BookingStatus.CONFIRMED);
        long pendingBookings = bookingRepository.countByShowIdAndStatus(showId, Booking.BookingStatus.PENDING);
        long cancelledBookings = bookingRepository.countByShowIdAndStatus(showId, Booking.BookingStatus.CANCELLED);
        
        int totalSeats = show.getCinemaHall().getTotalSeats();
        int bookedSeats = totalSeats - show.getAvailableSeats();
        double occupancyRate = totalSeats > 0 ? (double) bookedSeats / totalSeats * 100 : 0;
        
        return new ShowBookingStats(
            showId,
            totalSeats,
            bookedSeats,
            show.getAvailableSeats(),
            occupancyRate,
            totalBookings,
            confirmedBookings,
            pendingBookings,
            cancelledBookings
        );
    }
    
    /**
     * Get list of shows for a specific hall (used by CinemaHallService)
     */
    public List<Show> getShowsByHallId(Long hallId) {
        return showRepository.findByCinemaHallIdOrderByShowDateAscStartTimeAsc(hallId);
    }
    
    /**
     * Check if a hall has any active or upcoming shows
     */
    public boolean hallHasActiveShows(Long hallId) {
        List<Show> hallShows = getShowsByHallId(hallId);
        LocalDate today = LocalDate.now();
        
        return hallShows.stream()
                .anyMatch(show -> show.getIsActive() && !show.getIsDeleted() && 
                         (show.getShowDate().isAfter(today) || show.getShowDate().isEqual(today)));
    }
    
    /**
     * Get shows by date range
     */
    public List<Show> getShowsByDateRange(LocalDate startDate, LocalDate endDate) {
        return showRepository.findByShowDateBetweenAndIsActiveTrueAndIsDeletedFalseOrderByShowDateAscStartTimeAsc(
            startDate, endDate);
    }
    
    /**
     * Get today's shows
     */
    public List<Show> getTodayShows() {
        return getShowsByDateRange(LocalDate.now(), LocalDate.now());
    }
    
    /**
     * Update show available seats (used when bookings are made/cancelled)
     */
    public void updateAvailableSeats(Long showId, int seatsChange) throws Exception {
        Optional<Show> showOptional = showRepository.findById(showId);
        if (showOptional.isEmpty()) {
            throw new Exception("Show not found");
        }
        
        Show show = showOptional.get();
        int newAvailableSeats = show.getAvailableSeats() + seatsChange;
        
        // Validate seat count
        if (newAvailableSeats < 0) {
            throw new Exception("Cannot have negative available seats");
        }
        if (newAvailableSeats > show.getCinemaHall().getTotalSeats()) {
            throw new Exception("Available seats cannot exceed total hall capacity");
        }
        
        show.setAvailableSeats(newAvailableSeats);
        showRepository.save(show);
    }
    
    /**
     * Restore a soft-deleted show
     */
    public void restoreShow(Long id) throws Exception {
        Optional<Show> showOptional = showRepository.findById(id);
        if (showOptional.isEmpty()) {
            throw new Exception("Show not found");
        }
        
        Show show = showOptional.get();
        show.setIsDeleted(false);
        show.setDeletionReason(null);
        show.setDeletedAt(null);
        show.setIsActive(true);
        
        showRepository.save(show);
    }
    
    private void validateShowTiming(Show show) throws Exception {
        if (show.getId() != null) {
            // For updates, exclude the current show from conflict check
            List<Show> conflictingShows = showRepository.findConflictingShows(
                show.getCinemaHall().getId(),
                show.getShowDate(),
                show.getStartTime(),
                show.getEndTime()
            );
            conflictingShows.removeIf(s -> s.getId().equals(show.getId()));
            if (!conflictingShows.isEmpty()) {
                throw new Exception("Show timing conflicts with existing show in the same hall");
            }
        } else {
            // For new shows
            List<Show> conflictingShows = showRepository.findConflictingShows(
                show.getCinemaHall().getId(),
                show.getShowDate(),
                show.getStartTime(),
                show.getEndTime()
            );
            if (!conflictingShows.isEmpty()) {
                throw new Exception("Show timing conflicts with existing show in the same hall");
            }
        }
        
        // Validate show date is not in the past
        if (show.getShowDate().isBefore(LocalDate.now())) {
            throw new Exception("Cannot create show for past dates");
        }
        
        // Validate start time is before end time
        if (show.getStartTime() != null && show.getEndTime() != null && 
            !show.getStartTime().isBefore(show.getEndTime())) {
            throw new Exception("Start time must be before end time");
        }
        
        // Validate pricing
        if (show.getTicketPrice() != null && show.getTicketPrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new Exception("Ticket price must be greater than zero");
        }
        
        if (show.getBasePrice() != null && show.getBasePrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new Exception("Base price must be greater than zero");
        }
    }
    
    /**
     * Inner class to hold show booking statistics
     */
    public static class ShowBookingStats {
        private final Long showId;
        private final int totalSeats;
        private final int bookedSeats;
        private final int availableSeats;
        private final double occupancyRate;
        private final long totalBookings;
        private final long confirmedBookings;
        private final long pendingBookings;
        private final long cancelledBookings;
        
        public ShowBookingStats(Long showId, int totalSeats, int bookedSeats, int availableSeats, 
                               double occupancyRate, long totalBookings, long confirmedBookings, 
                               long pendingBookings, long cancelledBookings) {
            this.showId = showId;
            this.totalSeats = totalSeats;
            this.bookedSeats = bookedSeats;
            this.availableSeats = availableSeats;
            this.occupancyRate = occupancyRate;
            this.totalBookings = totalBookings;
            this.confirmedBookings = confirmedBookings;
            this.pendingBookings = pendingBookings;
            this.cancelledBookings = cancelledBookings;
        }
        
        // Getters
        public Long getShowId() { return showId; }
        public int getTotalSeats() { return totalSeats; }
        public int getBookedSeats() { return bookedSeats; }
        public int getAvailableSeats() { return availableSeats; }
        public double getOccupancyRate() { return occupancyRate; }
        public long getTotalBookings() { return totalBookings; }
        public long getConfirmedBookings() { return confirmedBookings; }
        public long getPendingBookings() { return pendingBookings; }
        public long getCancelledBookings() { return cancelledBookings; }
    }
}