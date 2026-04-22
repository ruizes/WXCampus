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
    private Integer nid;
    
    private Integer itemId;
    private Integer buyerId;
    private Integer sellerId;
    private BigDecimal offerPrice;
    private BigDecimal originalPrice;
    private Integer status;
    private String message;
    private String replyMessage;
    private LocalDate addedDate;
    private LocalTime addedTime;
    private LocalDate replyDate;
    private LocalTime replyTime;
}
