package com.wxcampus.entity;

import lombok.Data;
import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "secondhand_categories")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer cid;
    
    private String name;
    private String icon;
    private Integer sort;
    private Integer status;
    private LocalDate addedDate;
    private LocalTime addedTime;
}
