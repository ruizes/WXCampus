package com.wxcampus.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "items")
public class Items {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer iid;
    
    @Column(nullable = false)
    private String iname;
    
    @Column(nullable = false)
    private String icon;
    
    @Column(name = "originPrice", precision = 10, scale = 2)
    private BigDecimal originPrice;
    
    @Column(name = "realPrice", nullable = false, precision = 10, scale = 2)
    private BigDecimal realPrice;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal cost;
    
    @Column(nullable = false, length = 20)
    private String category;
    
    @Column(name = "restNum")
    private Integer restNum = 0;
    
    @Column(name = "addedDate", nullable = false)
    private LocalDate addedDate;
    
    @Column(name = "addedTime", nullable = false)
    private LocalTime addedTime;
}
