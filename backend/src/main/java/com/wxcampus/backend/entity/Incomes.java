package com.wxcampus.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;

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

@Data
@Entity
@Table(name = "informs")
class Informs {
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

@Data
@Entity
@Table(name = "ingoods")
class Ingoods {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer iid;
    
    @Column(nullable = false)
    private Integer rid;
    
    @Column(nullable = false)
    private Integer froms;
    
    @Column(nullable = false)
    private Integer tos;
    
    @Column(nullable = false)
    private Integer item;
    
    @Column(nullable = false)
    private Integer num;
    
    @Column(nullable = false)
    private Integer state;
    
    @Column(nullable = false)
    private Timestamp addedDT;
}

@Data
@Entity
@Table(name = "areasales")
class Areasales {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer asid;
    
    @Column(nullable = false)
    private Integer item;
    
    @Column(nullable = false)
    private Integer num;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal money;
    
    @Column(nullable = false)
    private Integer location;
    
    @Column(nullable = false, length = 127)
    private String month;
    
    @Column(nullable = false)
    private Timestamp addedDT;
}
