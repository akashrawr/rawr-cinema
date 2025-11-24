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
    
    @Column(name = "runtime_minutes")
    private Integer runtimeMinutes;
    
    @Column(name = "poster_path", length = 500)
    private String posterPath;
    
    private String genre;
    private String rating;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}