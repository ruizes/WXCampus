package com.wxcampus.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "items_on_sale")
public class ItemsOnSale {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer iosid;
    
    @Column(name = "iid", nullable = false)
    private Integer itemId;
    
    @Column(name = "minPrice", nullable = false, precision = 10, scale = 2)
    private BigDecimal minPrice;
    
    @Column(name = "maxPrice", nullable = false, precision = 10, scale = 2)
    private BigDecimal maxPrice;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    
    @Column(name = "restNum", nullable = false)
    private Integer restNum;
    
    @Column(name = "location", nullable = false)
    private Integer locationId;
    
    @Column(nullable = false)
    private Boolean isonsale;
    
    @Column(name = "addedDate", nullable = false)
    private LocalDate addedDate;
    
    @Column(name = "addedTime", nullable = false)
    private LocalTime addedTime;
}
