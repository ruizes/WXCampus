package com.wxcampus.backend.mq;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class OrderItemMessage implements Serializable {
    private Integer itemId;
    private Integer quantity;
    private BigDecimal price;
}
