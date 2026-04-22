package com.wxcampus.backend.mq;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class PaymentMessage implements Serializable {
    private String tradeNo;
    private String wxTradeNo;
    private BigDecimal totalMoney;
    private Integer rid;
    private String timeEnd;
    private Long timestamp;
}
