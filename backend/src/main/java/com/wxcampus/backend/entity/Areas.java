package com.wxcampus.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "areas")
public class Areas {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer aid;
    
    @Column(nullable = false)
    private String city;
    
    @Column(nullable = false)
    private String college;
    
    @Column(nullable = false)
    private String building;
    
    private Boolean state = false;
    
    @Column(name = "startTime")
    private LocalTime startTime;
    
    @Column(name = "endTime")
    private LocalTime endTime;
    
    @Column(name = "startPrice", precision = 10, scale = 2)
    private BigDecimal startPrice;
    
    @Column(name = "addedDate", nullable = false)
    private LocalDate addedDate;
    
    @Column(name = "addedTime", nullable = false)
    private LocalTime addedTime;
}
