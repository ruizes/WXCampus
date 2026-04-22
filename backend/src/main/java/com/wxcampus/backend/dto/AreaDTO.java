package com.wxcampus.backend.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalTime;

@Data
public class AreaDTO {
    private Integer aid;
    private String city;
    private String college;
    private String building;
    private Boolean state;
    private LocalTime startTime;
    private LocalTime endTime;
    private BigDecimal startPrice;
}
