package com.wxcampus.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.sql.Timestamp;

@Data
@Entity
@Table(name = "settings")
public class Settings {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer sid;
    
    @Column(nullable = false)
    private String key;
    
    @Column(nullable = false)
    private Integer value;
    
    @Column(nullable = false)
    private Timestamp addedDT;
}
