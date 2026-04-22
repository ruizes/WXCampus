package com.wxcampus.backend.mq;

import lombok.Data;
import java.io.Serializable;

@Data
public class InventoryMessage implements Serializable {
    private Integer itemId;
    private Integer locationId;
    private Integer quantity;
    private String operation;
    private Long timestamp;
}
