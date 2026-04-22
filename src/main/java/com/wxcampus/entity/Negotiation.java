package com.wxcampus.entity;

import lombok.Data;
import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "secondhand_negotiations")
public class Negotiation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nid")
    private Integer nid;

    @Column(name = "itemId")
    private Integer itemId;

    @Column(name = "buyerId")
    private Integer buyerId;

    @Column(name = "sellerId")
    private Integer sellerId;

    @Column(name = "offerPrice", precision = 10, scale = 2)
    private BigDecimal offerPrice;

    @Column(name = "originalPrice", precision = 10, scale = 2)
    private BigDecimal originalPrice;

    @Column(name = "status")
    private Integer status;

    @Column(name = "message", columnDefinition = "TEXT")
    private String message;

    @Column(name = "replyMessage", columnDefinition = "TEXT")
    private String replyMessage;

    @Column(name = "addedDate")
    private LocalDate addedDate;

    @Column(name = "addedTime")
    private LocalTime addedTime;

    @Column(name = "replyDate")
    private LocalDate replyDate;

    @Column(name = "replyTime")
    private LocalTime replyTime;
}
