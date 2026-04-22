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
    @Column(name = "iid")
    private Integer iid;

    @Column(name = "title")
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "currentPrice", precision = 10, scale = 2)
    private BigDecimal currentPrice;

    @Column(name = "category")
    private Integer category;

    @Column(name = "images", columnDefinition = "TEXT")
    private String images;

    @Column(name = "publisher")
    private Integer publisher;

    @Column(name = "location")
    private Integer location;

    @Column(name = "item_condition")
    private String condition;

    @Column(name = "isNegotiable")
    private Integer isNegotiable;

    @Column(name = "status")
    private Integer status;

    @Column(name = "viewCount")
    private Integer viewCount;

    @Column(name = "addedDate")
    private LocalDate addedDate;

    @Column(name = "addedTime")
    private LocalTime addedTime;

    @Column(name = "updatedDate")
    private LocalDate updatedDate;

    @Column(name = "updatedTime")
    private LocalTime updatedTime;
}
