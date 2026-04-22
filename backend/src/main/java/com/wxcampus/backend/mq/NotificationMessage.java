package com.wxcampus.backend.mq;

import lombok.Data;
import java.io.Serializable;

@Data
public class NotificationMessage implements Serializable {
    private Integer receiverId;
    private String type;
    private String title;
    private String content;
    private String tel;
    private Long timestamp;
}
