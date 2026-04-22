package com.wxcampus.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.sql.Timestamp;

@Data
@Entity
@Table(name = "applyfor")
public class Applyfor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer aid;
    
    @Column(nullable = false, length = 127)
    private String name;
    
    @Column(nullable = false, length = 127)
    private String tel;
    
    @Column(nullable = false, length = 127)
    private String city;
    
    @Column(nullable = false, length = 127)
    private String college;
    
    @Column(nullable = false, length = 127)
    private String building;
    
    @Column(nullable = false)
    private Integer state;
    
    @Column(nullable = false)
    private Timestamp addedDT;
}
