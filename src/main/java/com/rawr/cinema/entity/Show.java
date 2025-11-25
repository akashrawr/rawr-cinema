package com.rawr.cinema.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "shows", uniqueConstraints = {
    @UniqueConstraint(name = "uk_show_hall_time", columnNames = {"cinema_hall_id", "show_date", "start_time"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Show {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cinema_hall_id", nullable = false)
    private CinemaHall cinemaHall;
    
    @Column(name = "show_date", nullable = false)
    private LocalDate showDate;
    
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;
    
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;
    
    @Column(name = "base_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;
    
    @Column(name = "ticket_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal ticketPrice;
    
    @Column(name = "available_seats", nullable = false)
    private Integer availableSeats;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;
    
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
    
    @Column(name = "deletion_reason")
    private String deletionReason;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (isActive == null) {
            isActive = true;
        }
        if (isDeleted == null) {
            isDeleted = false;
        }
        // Set available seats to hall capacity by default
        if (availableSeats == null && cinemaHall != null) {
            availableSeats = cinemaHall.getTotalSeats();
        }
        // Set base price to ticket price if not set
        if (basePrice == null && ticketPrice != null) {
            basePrice = ticketPrice;
        }
        // Set ticket price to base price if not set
        if (ticketPrice == null && basePrice != null) {
            ticketPrice = basePrice;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Soft delete method
    public void softDelete(String reason) {
        this.isDeleted = true;
        this.isActive = false;
        this.deletedAt = LocalDateTime.now();
        this.deletionReason = reason;
    }
    
    // Helper method to get show duration in minutes
    public int getDurationMinutes() {
        if (movie != null && movie.getRuntimeMinutes() != null) {
            return movie.getRuntimeMinutes();
        }
        return 120; // Default 2 hours
    }
    
    // Helper method to check if show is upcoming
    public boolean isUpcoming() {
        LocalDateTime showDateTime = LocalDateTime.of(showDate, startTime);
        return showDateTime.isAfter(LocalDateTime.now());
    }
    
    // Helper method to check if show is deleted
    public boolean isDeleted() {
        return Boolean.TRUE.equals(isDeleted);
    }
    
    // Helper method to calculate discount percentage
    public BigDecimal getDiscountPercentage() {
        if (basePrice != null && ticketPrice != null && basePrice.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal discount = basePrice.subtract(ticketPrice);
            return discount.divide(basePrice, 4, java.math.RoundingMode.HALF_UP)
                          .multiply(new BigDecimal("100"));
        }
        return BigDecimal.ZERO;
    }
}