package com.rawr.cinema.repository;

import com.rawr.cinema.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ShowRepository extends JpaRepository<Show, Long> {
    @Query("SELECT s FROM Show s WHERE s.showDate >= :date ORDER BY s.showDate, s.startTime")
    List<Show> findUpcomingShows(@Param("date") LocalDate date);
    
    List<Show> findByMovieIdOrderByShowDateAscStartTimeAsc(Long movieId);
}