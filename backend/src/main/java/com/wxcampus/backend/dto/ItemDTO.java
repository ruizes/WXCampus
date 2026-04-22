package com.wxcampus.backend.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ItemDTO {
    private Integer iid;
    private String iname;
    private String icon;
    private BigDecimal price;
    private Integer restNum;
    private Integer sales;
    private String category;
    private BigDecimal realPrice;
    private BigDecimal cost;
}

@Data
class CartItemDTO {
    private Integer iid;
    private Integer num;
    private String iname;
    private String icon;
    private BigDecimal price;
    private Integer restNum;
}

@Data
class CartDTO {
    private List<CartItemDTO> items;
    private BigDecimal totalMoney;
    private Integer totalNum;
}
