package com.rawr.cinema.repository;

import com.rawr.cinema.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface ShowRepository extends JpaRepository<Show, Long> {
    
    @Query("SELECT s FROM Show s WHERE s.showDate >= :date AND s.isDeleted = false ORDER BY s.showDate, s.startTime")
    List<Show> findUpcomingShows(@Param("date") LocalDate date);
    
    @Query("SELECT s FROM Show s WHERE s.movie.id = :movieId AND s.isDeleted = false ORDER BY s.showDate, s.startTime")
    List<Show> findByMovieIdOrderByShowDateAscStartTimeAsc(@Param("movieId") Long movieId);
    
    @Query("SELECT s FROM Show s WHERE s.cinemaHall.id = :hallId AND s.isDeleted = false ORDER BY s.showDate, s.startTime")
    List<Show> findByCinemaHallIdOrderByShowDateAscStartTimeAsc(@Param("hallId") Long hallId);
    
    @Query("SELECT s FROM Show s WHERE s.showDate = :showDate AND s.isDeleted = false ORDER BY s.startTime")
    List<Show> findByShowDateOrderByStartTimeAsc(@Param("showDate") LocalDate showDate);
    
    @Query("SELECT s FROM Show s WHERE s.isActive = true AND s.isDeleted = false ORDER BY s.showDate, s.startTime")
    List<Show> findByIsActiveTrueOrderByShowDateAscStartTimeAsc();
    
    @Query("SELECT COUNT(s) FROM Show s WHERE s.isActive = true AND s.isDeleted = false")
    long countActiveShows();
    
    // Check for conflicting shows in same hall
    @Query("SELECT s FROM Show s WHERE s.cinemaHall.id = :hallId AND s.showDate = :showDate AND s.isDeleted = false " +
           "AND ((s.startTime <= :startTime AND s.endTime > :startTime) OR " +
           "(s.startTime < :endTime AND s.endTime >= :endTime) OR " +
           "(s.startTime >= :startTime AND s.endTime <= :endTime))")
    List<Show> findConflictingShows(@Param("hallId") Long hallId, 
                                   @Param("showDate") LocalDate showDate,
                                   @Param("startTime") LocalTime startTime, 
                                   @Param("endTime") LocalTime endTime);

       List<Show> findByShowDateBetweenAndIsActiveTrueAndIsDeletedFalseOrderByShowDateAscStartTimeAsc(
       LocalDate startDate, LocalDate endDate);
}