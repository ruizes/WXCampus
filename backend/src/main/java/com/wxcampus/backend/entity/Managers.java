package com.wxcampus.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "managers")
public class Managers {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer mid;
    
    @Column(nullable = false)
    private Integer ring;
    
    @Column(nullable = false)
    private String tel;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private String password;
    
    @Column(name = "location", nullable = false)
    private Integer locationId;
    
    @Column(name = "alipayNo", length = 32)
    private String alipayNo;
    
    private String shopname;
    private String shopimg;
    private String say;
    
    @Column(length = 32)
    private String idcard;
    
    @Column(length = 16)
    private String grade;
    
    @Column(length = 16)
    private String major;
    
    @Column(length = 32)
    private String stuid;
    
    private Boolean sex = true;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal totalsales = BigDecimal.ZERO;
    
    @Column(name = "addedDate", nullable = false)
    private LocalDate addedDate;
    
    @Column(name = "addedTime", nullable = false)
    private LocalTime addedTime;
}
