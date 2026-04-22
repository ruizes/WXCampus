package com.wxcampus.backend.dto;

import lombok.Data;
import java.util.List;

@Data
public class CreateOrderRequest {
    private Integer locationId;
    private String userName;
    private String room;
    private String tel;
    private String inform;
    private List<Integer> itemIds;
    private List<Integer> quantities;
}
