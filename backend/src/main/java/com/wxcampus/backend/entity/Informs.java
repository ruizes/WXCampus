package com.wxcampus.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.sql.Timestamp;

@Data
@Entity
@Table(name = "informs")
public class Informs {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer iid;
    
    @Column(nullable = false)
    private String type;
    
    @Column(nullable = false)
    private Integer tos;
    
    @Column(nullable = false)
    private Timestamp addedDT;
}
