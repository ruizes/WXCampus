package com.wxcampus.backend.mq.consumer;

import com.wxcampus.backend.config.RabbitMQConfig;
import com.wxcampus.backend.entity.*;
import com.wxcampus.backend.mq.*;
import com.wxcampus.backend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageConsumer {

    private final TradesRepository tradesRepository;
    private final ItemsOnSaleRepository itemsOnSaleRepository;
    private final InformsRepository informsRepository;
    private final AreasalesRepository areasalesRepository;
    private final AreasRepository areasRepository;
    private final IncomesRepository incomesRepository;
    private final ManagersRepository managersRepository;

    @RabbitListener(queues = RabbitMQConfig.ORDER_QUEUE)
    @Transactional
    public void handleOrderCreated(OrderMessage message) {
        log.info("处理订单创建消息: tradeNo={}", message.getTradeNo());
        try {
            for (OrderItemMessage item : message.getItems()) {
                InventoryMessage inventoryMsg = new InventoryMessage();
                inventoryMsg.setItemId(item.getItemId());
                inventoryMsg.setLocationId(message.getLocationId());
                inventoryMsg.setQuantity(item.getQuantity());
                inventoryMsg.setOperation("RESERVE");
                updateInventory(inventoryMsg);
            }
            
            NotificationMessage notifyMsg = new NotificationMessage();
            notifyMsg.setReceiverId(message.getSellerId());
            notifyMsg.setType("NEW_ORDER");
            notifyMsg.setTitle("新订单提醒");
            notifyMsg.setContent("您有新的订单，订单号：" + message.getTradeNo());
            createNotification(notifyMsg);
            
            log.info("订单创建消息处理完成: tradeNo={}", message.getTradeNo());
        } catch (Exception e) {
            log.error("处理订单创建消息失败: tradeNo={}", message.getTradeNo(), e);
            throw e;
        }
    }

    @RabbitListener(queues = RabbitMQConfig.PAYMENT_QUEUE)
    @Transactional
    public void handlePaymentSuccess(PaymentMessage message) {
        log.info("处理支付成功消息: tradeNo={}", message.getTradeNo());
        try {
            List<Trades> trades = tradesRepository.findByRid(message.getRid());
            if (trades.isEmpty()) {
                log.warn("未找到订单: rid={}", message.getRid());
                return;
            }

            Trades firstTrade = trades.get(0);
            int locationId = firstTrade.getLocation();
            BigDecimal totalMoney = message.getTotalMoney();

            for (Trades trade : trades) {
                trade.setState(0);
                trade.setWxtradeNo(message.getWxTradeNo());
                trade.setFinishedTimeStamp(Timestamp.valueOf(LocalDateTime.now()));
                tradesRepository.save(trade);

                updateAreaSales(trade, locationId);
            }

            updateIncomes(firstTrade.getSeller(), locationId, totalMoney);

            NotificationMessage notifyMsg = new NotificationMessage();
            notifyMsg.setReceiverId(firstTrade.getCustomer());
            notifyMsg.setType("PAYMENT_SUCCESS");
            notifyMsg.setTitle("支付成功");
            notifyMsg.setContent("您的订单支付成功，订单号：" + message.getTradeNo());
            createNotification(notifyMsg);

            log.info("支付成功消息处理完成: tradeNo={}", message.getTradeNo());
        } catch (Exception e) {
            log.error("处理支付成功消息失败: tradeNo={}", message.getTradeNo(), e);
            throw e;
        }
    }

    @RabbitListener(queues = RabbitMQConfig.INVENTORY_QUEUE)
    @Transactional
    public void handleInventoryUpdate(InventoryMessage message) {
        log.info("处理库存更新消息: itemId={}, operation={}", message.getItemId(), message.getOperation());
        try {
            updateInventory(message);
            log.info("库存更新消息处理完成: itemId={}", message.getItemId());
        } catch (Exception e) {
            log.error("处理库存更新消息失败: itemId={}", message.getItemId(), e);
            throw e;
        }
    }

    @RabbitListener(queues = RabbitMQConfig.NOTIFICATION_QUEUE)
    public void handleNotification(NotificationMessage message) {
        log.info("处理通知消息: receiverId={}, type={}", message.getReceiverId(), message.getType());
        try {
            createNotification(message);
            log.info("通知消息处理完成: receiverId={}", message.getReceiverId());
        } catch (Exception e) {
            log.error("处理通知消息失败: receiverId={}", message.getReceiverId(), e);
        }
    }

    private void updateInventory(InventoryMessage message) {
        ItemsOnSale item = itemsOnSaleRepository
            .findByItemIdAndLocationIdAndIsonsaleTrue(message.getItemId(), message.getLocationId())
            .orElseThrow(() -> new RuntimeException("商品不存在或已下架"));

        if ("RESERVE".equals(message.getOperation())) {
            if (item.getRestNum() < message.getQuantity()) {
                throw new RuntimeException("库存不足");
            }
            item.setRestNum(item.getRestNum() - message.getQuantity());
        } else if ("RESTORE".equals(message.getOperation())) {
            item.setRestNum(item.getRestNum() + message.getQuantity());
        }

        itemsOnSaleRepository.save(item);
    }

    private void updateAreaSales(Trades trade, int locationId) {
        String month = java.time.YearMonth.now().toString();
        
        Areas college = areasRepository.findById(locationId).orElse(null);
        if (college != null) {
            Areas rootArea = areasRepository.findByCityAndCollegeAndBuilding(
                college.getCity(), college.getCollege(), "").orElse(null);
            
            updateAreaSalesRecord(trade, locationId, month);
            if (rootArea != null) {
                updateAreaSalesRecord(trade, rootArea.getAid(), month);
            }
            updateAreaSalesRecord(trade, 0, month);
        }
    }

    private void updateAreaSalesRecord(Trades trade, int locationId, String month) {
        Areasales sales = areasalesRepository
            .findByItemAndLocationAndMonth(trade.getItem(), locationId, month)
            .orElseGet(() -> {
                Areasales newSales = new Areasales();
                newSales.setItem(trade.getItem());
                newSales.setLocation(locationId);
                newSales.setMonth(month);
                newSales.setNum(0);
                newSales.setMoney(BigDecimal.ZERO);
                newSales.setAddedDT(Timestamp.valueOf(LocalDateTime.now()));
                return newSales;
            });
        
        sales.setNum(sales.getNum() + trade.getOrderNum());
        sales.setMoney(sales.getMoney().add(trade.getPrice()));
        areasalesRepository.save(sales);
    }

    private void updateIncomes(int sellerId, int locationId, BigDecimal totalMoney) {
        Managers manager = managersRepository.findById(sellerId).orElse(null);
        if (manager != null) {
            Incomes income = incomesRepository.findByMid(manager.getMid())
                .orElseGet(() -> {
                    Incomes newIncome = new Incomes();
                    newIncome.setMid(manager.getMid());
                    newIncome.setSales(BigDecimal.ZERO);
                    newIncome.setAddedDT(Timestamp.valueOf(LocalDateTime.now()));
                    return newIncome;
                });
            income.setSales(income.getSales().add(totalMoney));
            incomesRepository.save(income);

            if (manager.getLocationId() != null && manager.getLocationId() > 0) {
                Areas area = areasRepository.findById(manager.getLocationId()).orElse(null);
                if (area != null) {
                    Managers collegeManager = managersRepository.findByLocationId(
                        areasRepository.findByCityAndCollegeAndBuilding(
                            area.getCity(), area.getCollege(), ""
                        ).map(Areas::getAid).orElse(0)
                    ).orElse(null);
                    
                    if (collegeManager != null && !collegeManager.getMid().equals(manager.getMid())) {
                        Incomes collegeIncome = incomesRepository.findByMid(collegeManager.getMid())
                            .orElseGet(() -> {
                                Incomes newIncome = new Incomes();
                                newIncome.setMid(collegeManager.getMid());
                                newIncome.setSales(BigDecimal.ZERO);
                                newIncome.setAddedDT(Timestamp.valueOf(LocalDateTime.now()));
                                return newIncome;
                            });
                        collegeIncome.setSales(collegeIncome.getSales().add(totalMoney));
                        incomesRepository.save(collegeIncome);
                    }
                }
            }

            Managers admin = managersRepository.findById(1).orElse(null);
            if (admin != null) {
                Incomes adminIncome = incomesRepository.findByMid(admin.getMid())
                    .orElseGet(() -> {
                        Incomes newIncome = new Incomes();
                        newIncome.setMid(admin.getMid());
                        newIncome.setSales(BigDecimal.ZERO);
                        newIncome.setAddedDT(Timestamp.valueOf(LocalDateTime.now()));
                        return newIncome;
                    });
                adminIncome.setSales(adminIncome.getSales().add(totalMoney));
                incomesRepository.save(adminIncome);
            }
        }
    }

    private void createNotification(NotificationMessage message) {
        Informs inform = new Informs();
        inform.setType(message.getType());
        inform.setTos(message.getReceiverId());
        inform.setAddedDT(Timestamp.valueOf(LocalDateTime.now()));
        informsRepository.save(inform);
    }
}
