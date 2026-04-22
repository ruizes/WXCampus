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
    @Column(name = "mid")
    private Integer mid;

    @Column(name = "orderId")
    private Integer orderId;

    @Column(name = "senderId")
    private Integer senderId;

    @Column(name = "receiverId")
    private Integer receiverId;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Column(name = "msg_type")
    private Integer type;

    @Column(name = "isRead")
    private Integer isRead;

    @Column(name = "addedDate")
    private LocalDate addedDate;

    @Column(name = "addedTime")
    private LocalTime addedTime;
}
