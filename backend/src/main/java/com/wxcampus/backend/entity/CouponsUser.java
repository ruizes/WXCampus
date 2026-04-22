package com.wxcampus.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.sql.Timestamp;

@Data
@Entity
@Table(name = "coupons_user")
public class CouponsUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer cuid;
    
    @Column(nullable = false)
    private Integer cid;
    
    @Column(nullable = false)
    private Integer owner;
    
    private Boolean used = false;
    
    @Column(nullable = false)
    private java.time.LocalDate endDate;
    
    @Column(nullable = false)
    private java.time.LocalDate addedDate;
    
    @Column(nullable = false)
    private java.time.LocalTime addedTime;
}
