package com.wxcampus.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "advices")
public class Advices {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer aid;
    
    @Column(nullable = false)
    private Integer uid;
    
    @Column(nullable = false, length = 32)
    private String type;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    
    @Column(nullable = false)
    private Integer location;
    
    @Column(nullable = false)
    private LocalDate addedDate;
    
    @Column(nullable = false)
    private LocalTime addedTime;
}

@Data
@Entity
@Table(name = "applyfor")
class Applyfor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer aid;
    
    @Column(nullable = false, length = 127)
    private String name;
    
    @Column(nullable = false, length = 127)
    private String tel;
    
    @Column(nullable = false, length = 127)
    private String city;
    
    @Column(nullable = false, length = 127)
    private String college;
    
    @Column(nullable = false, length = 127)
    private String building;
    
    @Column(nullable = false)
    private Integer state;
    
    @Column(nullable = false)
    private Timestamp addedDT;
}

@Data
@Entity
@Table(name = "applyincome")
class Applyincome {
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

@Data
@Entity
@Table(name = "settings")
class Settings {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer sid;
    
    @Column(nullable = false)
    private String key;
    
    @Column(nullable = false)
    private Integer value;
    
    @Column(nullable = false)
    private Timestamp addedDT;
}
