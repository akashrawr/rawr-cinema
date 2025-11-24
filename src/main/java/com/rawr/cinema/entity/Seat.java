package com.rawr.cinema.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "seats")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Seat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hall_id", nullable = false)
    private CinemaHall hall;
    
    @Column(name = "row_label", nullable = false, length = 1)
    private String rowLabel;
    
    @Column(name = "col_number", nullable = false)
    private Integer colNumber;
    
    @Column(name = "seat_label", nullable = false)
    private String seatLabel;
    
    @Enumerated(EnumType.STRING)
    private Category category = Category.NORMAL;
    
    @Column(name = "price_multiplier", precision = 5, scale = 2)
    private BigDecimal priceMultiplier = BigDecimal.valueOf(1.00);
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    public enum Category {
        NORMAL, PREMIUM, VIP
    }
}