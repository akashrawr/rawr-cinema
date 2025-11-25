package com.rawr.cinema.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "cinema_halls")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CinemaHall {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "total_seats", nullable = false)
    private Integer totalSeats;
    
    @Column(name = "rows_count", nullable = false)
    private Integer rowsCount;
    
    @Column(name = "seats_per_row", nullable = false)
    private Integer seatsPerRow;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "hall_type")
    private HallType hallType;
    
    @Column(name = "screen_type")
    private String screenType;
    
    @Column(name = "sound_system")
    private String soundSystem;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(name = "is_deleted")
    private Boolean isDeleted = false;
    
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
    
    @Column(name = "deletion_reason")
    private String deletionReason;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum HallType {
        STANDARD("Standard"),
        PREMIUM("Premium"),
        VIP("VIP"),
        IMAX("IMAX"),
        GOLD_CLASS("Gold Class");
        
        private final String displayName;
        
        HallType(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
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
        // Calculate total seats
        if (rowsCount != null && seatsPerRow != null) {
            totalSeats = rowsCount * seatsPerRow;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        // Recalculate total seats
        if (rowsCount != null && seatsPerRow != null) {
            totalSeats = rowsCount * seatsPerRow;
        }
    }
    
    // Soft delete method
    public void softDelete(String reason) {
        this.isDeleted = true;
        this.isActive = false;
        this.deletedAt = LocalDateTime.now();
        this.deletionReason = reason;
    }
    
    // Helper method to check if hall is deleted
    public boolean isDeleted() {
        return Boolean.TRUE.equals(isDeleted);
    }
}