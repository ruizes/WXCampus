package com.wxcampus.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.sql.Timestamp;

@Data
@Entity
@Table(name = "incomes")
public class Incomes {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer iid;
    
    @Column(nullable = false)
    private Integer mid;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal sales;
    
    @Column(nullable = false)
    private Timestamp addedDT;
}
