package com.rawr.cinema.repository;

import com.rawr.cinema.entity.CinemaHall;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CinemaHallRepository extends JpaRepository<CinemaHall, Long> {
    
    List<CinemaHall> findByIsActiveTrue();
    
    Optional<CinemaHall> findByNameIgnoreCase(String name);
    
    boolean existsByNameIgnoreCase(String name);
    
    @Query("SELECT COUNT(h) FROM CinemaHall h WHERE h.isActive = true")
    long countActiveHalls();
    
    @Query("SELECT SUM(h.totalSeats) FROM CinemaHall h WHERE h.isActive = true")
    Long getTotalSeatsCapacity();
}