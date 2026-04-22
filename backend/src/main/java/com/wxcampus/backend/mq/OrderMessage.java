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
