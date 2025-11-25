package com.rawr.cinema.repository;

import com.rawr.cinema.entity.BookingItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingItemRepository extends JpaRepository<BookingItem, Long> {
    
    List<BookingItem> findByBookingId(Long bookingId);
    
    @Query("SELECT bi FROM BookingItem bi WHERE bi.booking.show.id = :showId")
    List<BookingItem> findByShowId(@Param("showId") Long showId);
    
    @Query("SELECT bi.seatNumber FROM BookingItem bi WHERE bi.booking.show.id = :showId AND bi.booking.status != 'CANCELLED'")
    List<String> findBookedSeatsByShowId(@Param("showId") Long showId);
}