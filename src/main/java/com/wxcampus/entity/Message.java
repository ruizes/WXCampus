package com.wxcampus.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "secondhand_messages")
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer mid;
    
    private Integer orderId;
    private Integer senderId;
    private Integer receiverId;
    private String content;
    
    @Column(name = "msg_type")
    private Integer type;
    
    private Integer isRead;
    private LocalDate addedDate;
    private LocalTime addedTime;
}
