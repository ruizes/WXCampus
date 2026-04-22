package com.wxcampus.backend.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class CartDTO {
    private List<CartItemDTO> items;
    private BigDecimal totalMoney;
    private Integer totalNum;
}
