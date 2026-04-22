package com.wxcampus.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.sql.Timestamp;

@Data
@Entity
@Table(name = "areasales")
public class Areasales {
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
