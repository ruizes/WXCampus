package com.wxcampus.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "trades")
public class Trades {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer tid;
    
    @Column(nullable = false)
    private Integer rid;
    
    @Column(nullable = false)
    private String tradeNo;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalmoney;
    
    private String wxtradeNo;
    
    @Column(nullable = false)
    private Integer customer;
    
    @Column(nullable = false)
    private Integer seller;
    
    @Column(nullable = false)
    private Integer location;
    
    @Column(nullable = false)
    private Integer item;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    
    @Column(nullable = false)
    private Integer orderNum;
    
    @Column(nullable = false, length = 127)
    private String room;
    
    @Column(length = 127)
    private String inform;
    
    @Column(nullable = false)
    private Integer state;
    
    @Column(nullable = false)
    private LocalDate addedDate;
    
    @Column(nullable = false)
    private LocalTime addedTime;
    
    private Timestamp finishedTimeStamp;
}
