package com.wxcampus.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "secondhand_categories")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cid")
    private Integer cid;
    
    @Column(name = "name")
    private String name;
    
    @Column(name = "icon")
    private String icon;
    
    @Column(name = "sort")
    private Integer sort;
    
    @Column(name = "status")
    private Integer status;
    
    @Column(name = "addedDate")
    private LocalDate addedDate;
    
    @Column(name = "addedTime")
    private LocalTime addedTime;
}
