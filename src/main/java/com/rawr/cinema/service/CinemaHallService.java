package com.rawr.cinema.service;

import com.rawr.cinema.entity.CinemaHall;
import com.rawr.cinema.repository.CinemaHallRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CinemaHallService {
    
    @Autowired
    private CinemaHallRepository cinemaHallRepository;
    
    @Autowired
    private ShowService showService;
    
    public List<CinemaHall> getAllHalls() {
        return cinemaHallRepository.findAll();
    }
    
    public List<CinemaHall> getActiveHalls() {
        return cinemaHallRepository.findByIsActiveTrue();
    }
    
    public Optional<CinemaHall> getHallById(Long id) {
        return cinemaHallRepository.findById(id);
    }
    
    public CinemaHall saveHall(CinemaHall hall) {
        return cinemaHallRepository.save(hall);
    }
    
    public CinemaHall createHall(CinemaHall hall) throws Exception {
        // Check if hall name already exists
        if (cinemaHallRepository.existsByNameIgnoreCase(hall.getName())) {
            throw new Exception("Hall with name '" + hall.getName() + "' already exists");
        }
        return cinemaHallRepository.save(hall);
    }
    
    public CinemaHall updateHall(Long id, CinemaHall hallDetails) throws Exception {
        Optional<CinemaHall> existingHall = cinemaHallRepository.findById(id);
        if (existingHall.isEmpty()) {
            throw new Exception("Hall not found");
        }
        
        CinemaHall hall = existingHall.get();
        
        // Check if new name conflicts with existing halls (excluding current hall)
        if (!hall.getName().equalsIgnoreCase(hallDetails.getName()) && 
            cinemaHallRepository.existsByNameIgnoreCase(hallDetails.getName())) {
            throw new Exception("Hall with name '" + hallDetails.getName() + "' already exists");
        }
        
        hall.setName(hallDetails.getName());
        hall.setDescription(hallDetails.getDescription());
        hall.setRowsCount(hallDetails.getRowsCount());
        hall.setSeatsPerRow(hallDetails.getSeatsPerRow());
        hall.setHallType(hallDetails.getHallType());
        hall.setScreenType(hallDetails.getScreenType());
        hall.setSoundSystem(hallDetails.getSoundSystem());
        hall.setIsActive(hallDetails.getIsActive());
        
        return cinemaHallRepository.save(hall);
    }
    
    public void deleteHall(Long id) throws Exception {
        Optional<CinemaHall> hallOptional = cinemaHallRepository.findById(id);
        if (hallOptional.isEmpty()) {
            throw new Exception("Hall not found");
        }
        
        CinemaHall hall = hallOptional.get();
        
        // Check if hall has any active or upcoming shows
        if (showService.hallHasActiveShows(id)) {
            // Soft delete - just mark as inactive if there are active shows
            hall.setIsActive(false);
            cinemaHallRepository.save(hall);
            throw new Exception("Hall has active or upcoming shows and has been deactivated instead of deleted");
        } else {
            // Hard delete if no active shows
            cinemaHallRepository.deleteById(id);
        }
    }
    
    public long getActiveHallsCount() {
        return cinemaHallRepository.countActiveHalls();
    }
    
    public long getTotalSeatsCapacity() {
        Long capacity = cinemaHallRepository.getTotalSeatsCapacity();
        return capacity != null ? capacity : 0L;
    }
}