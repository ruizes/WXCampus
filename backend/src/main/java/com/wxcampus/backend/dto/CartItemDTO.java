package com.wxcampus.backend.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CartItemDTO {
    private Integer iid;
    private Integer num;
    private String iname;
    private String icon;
    private BigDecimal price;
    private Integer restNum;
}
