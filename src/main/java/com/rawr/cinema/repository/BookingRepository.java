package com.rawr.cinema.repository;

import com.rawr.cinema.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    
    List<Booking> findAllByOrderByCreatedAtDesc();
    
    List<Booking> findByShowIdOrderByCreatedAtDesc(Long showId);
    
    long countByStatus(Booking.BookingStatus status);
    
    long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    
    List<Booking> findByStatus(Booking.BookingStatus status);
    
    List<Booking> findByEmailOrderByCreatedAtDesc(String email);
    
    List<Booking> findByPhoneOrderByCreatedAtDesc(String phone);
    
    @Query("SELECT b FROM Booking b WHERE b.show.showDate = CURRENT_DATE ORDER BY b.createdAt DESC")
    List<Booking> findTodayBookings();
    
    @Query("SELECT b FROM Booking b WHERE b.bookingReference = :ref")
    List<Booking> findByBookingReference(@Param("ref") String bookingReference);

    @Query("SELECT b FROM Booking b WHERE b.show.showDate = :date AND b.status = 'CONFIRMED' ORDER BY b.createdAt DESC")
    List<Booking> findUpcomingBookings(@Param("date") LocalDate date);

    boolean existsByShowId(Long showId);

    boolean existsByShowIdAndStatusIn(Long showId, List<Booking.BookingStatus> statuses);

    long countByShowId(Long showId);

    long countByShowIdAndStatus(Long showId, Booking.BookingStatus status);
}