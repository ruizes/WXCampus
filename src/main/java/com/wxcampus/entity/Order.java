package com.wxcampus.entity;

import lombok.Data;
import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "secondhand_orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "oid")
    private Integer oid;

    @Column(name = "orderNo")
    private String orderNo;

    @Column(name = "itemId")
    private Integer itemId;

    @Column(name = "buyerId")
    private Integer buyerId;

    @Column(name = "sellerId")
    private Integer sellerId;

    @Column(name = "negotiationId")
    private Integer negotiationId;

    @Column(name = "itemName")
    private String itemName;

    @Column(name = "itemImage")
    private String itemImage;

    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "location")
    private Integer location;

    @Column(name = "contactWay")
    private String contactWay;

    @Column(name = "meetingPlace")
    private String meetingPlace;

    @Column(name = "buyerMessage", columnDefinition = "TEXT")
    private String buyerMessage;

    @Column(name = "status")
    private Integer status;

    @Column(name = "addedDate")
    private LocalDate addedDate;

    @Column(name = "addedTime")
    private LocalTime addedTime;

    @Column(name = "confirmedDate")
    private LocalDate confirmedDate;

    @Column(name = "confirmedTime")
    private LocalTime confirmedTime;

    @Column(name = "inspectedDate")
    private LocalDate inspectedDate;

    @Column(name = "inspectedTime")
    private LocalTime inspectedTime;

    @Column(name = "completedDate")
    private LocalDate completedDate;

    @Column(name = "completedTime")
    private LocalTime completedTime;

    @Column(name = "canceledDate")
    private LocalDate canceledDate;

    @Column(name = "canceledTime")
    private LocalTime canceledTime;

    @Column(name = "cancelReason", columnDefinition = "TEXT")
    private String cancelReason;
}
