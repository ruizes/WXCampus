package com.wxcampus.entity;

import lombok.Data;
import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "secondhand_items")
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer iid;
    
    private String title;
    private String description;
    private BigDecimal price;
    private BigDecimal currentPrice;
    private Integer category;
    private String images;
    private Integer publisher;
    private Integer location;
    
    @Column(name = "item_condition")
    private String condition;
    
    private Integer isNegotiable;
    private Integer status;
    private Integer viewCount;
    private LocalDate addedDate;
    private LocalTime addedTime;
    private LocalDate updatedDate;
    private LocalTime updatedTime;
}
