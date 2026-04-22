package com.wxcampus.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.sql.Timestamp;

@Data
@Entity
@Table(name = "ingoods")
public class Ingoods {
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
