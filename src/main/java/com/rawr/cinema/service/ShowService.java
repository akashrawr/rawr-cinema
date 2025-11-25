package com.rawr.cinema.service;

import com.rawr.cinema.entity.Show;
import com.rawr.cinema.entity.Movie;
import com.rawr.cinema.entity.CinemaHall;
import com.rawr.cinema.repository.ShowRepository;
import com.rawr.cinema.repository.MovieRepository;
import com.rawr.cinema.repository.CinemaHallRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
public class ShowService {
    
    @Autowired
    private ShowRepository showRepository;
    
    @Autowired
    private MovieRepository movieRepository;
    
    @Autowired
    private CinemaHallRepository cinemaHallRepository;
    
    // TODO: Inject BookingRepository when Booking entity is created
    // @Autowired
    // private BookingRepository bookingRepository;
    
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
    
    // Update the createShow method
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
        show.setMovie(showDetails.getMovie());
        show.setCinemaHall(showDetails.getCinemaHall());
        show.setShowDate(showDetails.getShowDate());
        show.setStartTime(showDetails.getStartTime());
        show.setEndTime(showDetails.getEndTime());
        show.setTicketPrice(showDetails.getTicketPrice());
        show.setIsActive(showDetails.getIsActive());
        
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
            showRepository.save(show);
            throw new Exception("Show has active bookings and has been deactivated instead of deleted");
        } else {
            // Hard delete if no bookings
            showRepository.deleteById(id);
        }
    }
    
    public long getActiveShowsCount() {
        return showRepository.countActiveShows();
    }
    
    public List<Movie> getAllActiveMovies() {
        return movieRepository.findAll(); // You may want to filter active movies
    }
    
    public List<CinemaHall> getAllActiveHalls() {
        return cinemaHallRepository.findByIsActiveTrue();
    }
    
    /**
     * Check if a show has active bookings
     * For now returns false, but will be implemented when Booking entity is created
     */
    private boolean hasActiveBookings(Show show) {
        // TODO: Implement when Booking entity is created
        // return bookingRepository.existsByShowIdAndStatus(show.getId(), BookingStatus.CONFIRMED);
        
        // For now, we'll check if available seats is less than total seats
        // This indicates some seats have been booked
        if (show.getCinemaHall() != null) {
            return show.getAvailableSeats() < show.getCinemaHall().getTotalSeats();
        }
        return false;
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
                .anyMatch(show -> show.getIsActive() && 
                         (show.getShowDate().isAfter(today) || show.getShowDate().isEqual(today)));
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
    }
}