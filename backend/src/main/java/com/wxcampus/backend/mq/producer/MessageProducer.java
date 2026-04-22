package com.wxcampus.backend.mq.producer;

import com.wxcampus.backend.config.RabbitMQConfig;
import com.wxcampus.backend.mq.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageProducer {

    private final RabbitTemplate rabbitTemplate;

    public void sendOrderCreatedMessage(OrderMessage message) {
        message.setTimestamp(System.currentTimeMillis());
        log.info("发送订单创建消息: tradeNo={}", message.getTradeNo());
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.ORDER_EXCHANGE,
            RabbitMQConfig.ORDER_ROUTING_KEY,
            message
        );
    }

    public void sendPaymentSuccessMessage(PaymentMessage message) {
        message.setTimestamp(System.currentTimeMillis());
        log.info("发送支付成功消息: tradeNo={}", message.getTradeNo());
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.PAYMENT_EXCHANGE,
            RabbitMQConfig.PAYMENT_ROUTING_KEY,
            message
        );
    }

    public void sendNotificationMessage(NotificationMessage message) {
        message.setTimestamp(System.currentTimeMillis());
        log.info("发送通知消息: receiverId={}, type={}", message.getReceiverId(), message.getType());
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.NOTIFICATION_EXCHANGE,
            RabbitMQConfig.NOTIFICATION_ROUTING_KEY,
            message
        );
    }

    public void sendInventoryUpdateMessage(InventoryMessage message) {
        message.setTimestamp(System.currentTimeMillis());
        log.info("发送库存更新消息: itemId={}, operation={}", message.getItemId(), message.getOperation());
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.INVENTORY_EXCHANGE,
            RabbitMQConfig.INVENTORY_ROUTING_KEY,
            message
        );
    }
}
