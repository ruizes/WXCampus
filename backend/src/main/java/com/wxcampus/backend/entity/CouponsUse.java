package com.wxcampus.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.sql.Timestamp;

@Data
@Entity
@Table(name = "coupons_use")
public class CouponsUse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer cuid;
    
    @Column(nullable = false)
    private Integer cid;
    
    @Column(nullable = false)
    private Integer rid;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal realpay;
    
    @Column(nullable = false)
    private java.time.LocalDate addedDate;
    
    @Column(nullable = false)
    private java.time.LocalTime addedTime;
}
