package com.wxcampus.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "promotion")
public class Promotion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer pid;
    
    @Column(nullable = false)
    private String content;
    
    private Integer location;
    
    @Column(nullable = false)
    private Boolean isshow;
    
    @Column(nullable = false)
    private Timestamp addedDT;
}

@Data
@Entity
@Table(name = "advertisement")
class Advertisement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer astid;
    
    @Column(nullable = false)
    private String img;
    
    @Column(nullable = false)
    private LocalDate addedDate;
    
    @Column(nullable = false)
    private LocalTime addedTime;
}
