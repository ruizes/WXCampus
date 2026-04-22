package com.wxcampus.backend.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
public class OrderDTO {
    private Integer rid;
    private String tradeNo;
    private BigDecimal totalMoney;
    private Integer state;
    private LocalDate addedDate;
    private LocalTime addedTime;
    private List<OrderItemDTO> items;
    private String wxTradeNo;
    private String room;
    private String inform;
    private Integer sellerId;
    private Integer locationId;
}

@Data
class OrderItemDTO {
    private Integer itemId;
    private String itemName;
    private String itemIcon;
    private BigDecimal price;
    private Integer orderNum;
}

@Data
class CreateOrderRequest {
    private Integer locationId;
    private String userName;
    private String room;
    private String tel;
    private String inform;
    private List<Integer> itemIds;
    private List<Integer> quantities;
}

@Data
class PaymentRequest {
    private String tradeNo;
}
