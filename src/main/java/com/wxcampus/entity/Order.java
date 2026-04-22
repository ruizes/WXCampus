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
    private Integer oid;
    
    private String orderNo;
    private Integer itemId;
    private Integer buyerId;
    private Integer sellerId;
    private Integer negotiationId;
    private String itemName;
    private String itemImage;
    private BigDecimal price;
    private Integer location;
    private String contactWay;
    private String meetingPlace;
    private String buyerMessage;
    private Integer status;
    private LocalDate addedDate;
    private LocalTime addedTime;
    private LocalDate confirmedDate;
    private LocalTime confirmedTime;
    private LocalDate inspectedDate;
    private LocalTime inspectedTime;
    private LocalDate completedDate;
    private LocalTime completedTime;
    private LocalDate canceledDate;
    private LocalTime canceledTime;
    private String cancelReason;
}
