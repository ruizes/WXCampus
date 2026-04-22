package com.wxcampus.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.sql.Timestamp;

@Data
@Entity
@Table(name = "applyincome")
public class Applyincome {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer aid;
    
    @Column(nullable = false, length = 127)
    private String name;
    
    @Column(nullable = false, length = 127)
    private String tel;
    
    @Column(nullable = false, length = 127)
    private String cardNo;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal sales;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal income;
    
    @Column(nullable = false)
    private Integer state;
    
    @Column(nullable = false)
    private Timestamp addedDT;
}
