package com.wxcampus.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.sql.Timestamp;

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
