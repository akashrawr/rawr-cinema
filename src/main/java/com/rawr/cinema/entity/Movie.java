package com.rawr.cinema.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "movies")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Movie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    private String genre;
    
    @Column(name = "runtime_minutes")
    private Integer runtimeMinutes;
    
    private String rating;
    
    // Store poster as BLOB - use @Lob annotation for large binary data
    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "poster_data")
    private byte[] posterData;
    
    @Column(name = "poster_content_type")
    private String posterContentType;
    
    @Column(name = "poster_filename")
    private String posterFilename;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}