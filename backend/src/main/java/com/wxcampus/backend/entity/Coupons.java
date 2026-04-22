package com.wxcampus.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "coupons")
public class Coupons {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer cid;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal money;
    
    @Column(nullable = false)
    private LocalDate addedDate;
    
    @Column(nullable = false)
    private LocalTime addedTime;
}

@Data
@Entity
@Table(name = "coupons_user")
class CouponsUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer cuid;
    
    @Column(nullable = false)
    private Integer cid;
    
    @Column(nullable = false)
    private Integer owner;
    
    private Boolean used = false;
    
    @Column(nullable = false)
    private LocalDate endDate;
    
    @Column(nullable = false)
    private LocalDate addedDate;
    
    @Column(nullable = false)
    private LocalTime addedTime;
}

@Data
@Entity
@Table(name = "coupons_use")
class CouponsUse {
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
    private LocalDate addedDate;
    
    @Column(nullable = false)
    private LocalTime addedTime;
}
