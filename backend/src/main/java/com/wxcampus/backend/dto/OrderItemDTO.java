package com.wxcampus.backend.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderItemDTO {
    private Integer itemId;
    private String itemName;
    private String itemIcon;
    private BigDecimal price;
    private Integer orderNum;
}
