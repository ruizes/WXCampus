package com.wxcampus.backend.mq;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderMessage implements Serializable {
    private Integer rid;
    private String tradeNo;
    private Integer customerId;
    private Integer sellerId;
    private Integer locationId;
    private BigDecimal totalMoney;
    private List<OrderItemMessage> items;
    private Long timestamp;
}

@Data
class OrderItemMessage implements Serializable {
    private Integer itemId;
    private Integer quantity;
    private BigDecimal price;
}

@Data
public class PaymentMessage implements Serializable {
    private String tradeNo;
    private String wxTradeNo;
    private BigDecimal totalMoney;
    private Integer rid;
    private String timeEnd;
    private Long timestamp;
}

@Data
public class NotificationMessage implements Serializable {
    private Integer receiverId;
    private String type;
    private String title;
    private String content;
    private String tel;
    private Long timestamp;
}

@Data
public class InventoryMessage implements Serializable {
    private Integer itemId;
    private Integer locationId;
    private Integer quantity;
    private String operation;
    private Long timestamp;
}
