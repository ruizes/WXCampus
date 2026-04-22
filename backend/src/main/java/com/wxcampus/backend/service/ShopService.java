package com.wxcampus.backend.service;

import com.wxcampus.backend.dto.*;
import com.wxcampus.backend.entity.*;
import com.wxcampus.backend.mq.*;
import com.wxcampus.backend.mq.producer.MessageProducer;
import com.wxcampus.backend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShopService {

    private final UserRepository userRepository;
    private final AreasRepository areasRepository;
    private final ItemsRepository itemsRepository;
    private final ItemsOnSaleRepository itemsOnSaleRepository;
    private final TradesRepository tradesRepository;
    private final ManagersRepository managersRepository;
    private final MessageProducer messageProducer;

    @Value("${wechat.notify-url}")
    private String notifyUrl;

    private final Map<Integer, Map<Integer, Integer>> userCarts = new HashMap<>();

    public void addToCart(Integer userId, Integer itemId, Integer type) {
        Map<Integer, Integer> cart = userCarts.computeIfAbsent(userId, k -> new HashMap<>());
        
        if (type == 0) {
            cart.merge(itemId, 1, Integer::sum);
        } else {
            if (cart.containsKey(itemId)) {
                int current = cart.get(itemId);
                if (current <= 1) {
                    cart.remove(itemId);
                } else {
                    cart.put(itemId, current - 1);
                }
            }
        }
    }

    public CartDTO getCart(Integer userId, Integer areaId) {
        CartDTO cartDTO = new CartDTO();
        Map<Integer, Integer> cart = userCarts.getOrDefault(userId, new HashMap<>());
        
        List<CartItemDTO> items = new ArrayList<>();
        BigDecimal totalMoney = BigDecimal.ZERO;
        int totalNum = 0;

        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            Integer itemId = entry.getKey();
            Integer quantity = entry.getValue();

            ItemsOnSale ios = itemsOnSaleRepository
                .findByItemIdAndLocationIdAndIsonsaleTrue(itemId, areaId)
                .orElse(null);
            
            if (ios != null) {
                Items item = itemsRepository.findById(itemId).orElse(null);
                if (item != null) {
                    CartItemDTO dto = new CartItemDTO();
                    dto.setIid(itemId);
                    dto.setNum(quantity);
                    dto.setIname(item.getIname());
                    dto.setIcon(item.getIcon());
                    dto.setPrice(ios.getPrice());
                    dto.setRestNum(ios.getRestNum());
                    
                    items.add(dto);
                    totalMoney = totalMoney.add(ios.getPrice().multiply(BigDecimal.valueOf(quantity)));
                    totalNum += quantity;
                }
            }
        }

        cartDTO.setItems(items);
        cartDTO.setTotalMoney(totalMoney);
        cartDTO.setTotalNum(totalNum);
        return cartDTO;
    }

    public void clearCart(Integer userId) {
        userCarts.remove(userId);
    }

    @Transactional
    public Map<String, Object> createOrder(Integer userId, CreateOrderRequest request) {
        Map<Integer, Integer> cart = userCarts.getOrDefault(userId, new HashMap<>());
        if (cart.isEmpty()) {
            throw new RuntimeException("购物车为空");
        }

        Areas area = areasRepository.findById(request.getLocationId())
            .orElseThrow(() -> new RuntimeException("区域不存在"));

        BigDecimal totalMoney = BigDecimal.ZERO;
        List<OrderItemMessage> orderItems = new ArrayList<>();
        
        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            Integer itemId = entry.getKey();
            Integer quantity = entry.getValue();

            ItemsOnSale ios = itemsOnSaleRepository
                .findByItemIdAndLocationIdAndIsonsaleTrue(itemId, request.getLocationId())
                .orElseThrow(() -> new RuntimeException("商品不存在或已下架: " + itemId));

            if (ios.getRestNum() < quantity) {
                throw new RuntimeException("库存不足: " + itemId);
            }

            BigDecimal itemTotal = ios.getPrice().multiply(BigDecimal.valueOf(quantity));
            totalMoney = totalMoney.add(itemTotal);

            OrderItemMessage itemMsg = new OrderItemMessage();
            itemMsg.setItemId(itemId);
            itemMsg.setQuantity(quantity);
            itemMsg.setPrice(ios.getPrice());
            orderItems.add(itemMsg);
        }

        if (totalMoney.compareTo(area.getStartPrice()) < 0) {
            throw new RuntimeException("未满起送费");
        }

        if (totalMoney.compareTo(BigDecimal.valueOf(15)) >= 0) {
            totalMoney = totalMoney.subtract(BigDecimal.valueOf(2));
        }

        Managers manager = managersRepository.findByLocationId(request.getLocationId())
            .orElseThrow(() -> new RuntimeException("该区域暂无商家"));

        Integer maxRid = tradesRepository.findMaxRid();
        Integer rid = (maxRid == null) ? 1 : maxRid + 1;
        String tradeNo = generateTradeNo();

        for (OrderItemMessage itemMsg : orderItems) {
            Trades trade = new Trades();
            trade.setRid(rid);
            trade.setTradeNo(tradeNo);
            trade.setTotalmoney(totalMoney);
            trade.setCustomer(userId);
            trade.setSeller(manager.getMid());
            trade.setLocation(request.getLocationId());
            trade.setItem(itemMsg.getItemId());
            trade.setPrice(itemMsg.getPrice().multiply(BigDecimal.valueOf(itemMsg.getQuantity())));
            trade.setOrderNum(itemMsg.getQuantity());
            trade.setRoom(request.getRoom());
            trade.setInform(request.getInform());
            trade.setState(2);
            trade.setAddedDate(LocalDate.now());
            trade.setAddedTime(LocalTime.now());
            tradesRepository.save(trade);
        }

        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            user.setName(request.getUserName());
            user.setRoom(request.getRoom());
            user.setTel(request.getTel());
            userRepository.save(user);
        }

        OrderMessage orderMsg = new OrderMessage();
        orderMsg.setRid(rid);
        orderMsg.setTradeNo(tradeNo);
        orderMsg.setCustomerId(userId);
        orderMsg.setSellerId(manager.getMid());
        orderMsg.setLocationId(request.getLocationId());
        orderMsg.setTotalMoney(totalMoney);
        orderMsg.setItems(orderItems);
        messageProducer.sendOrderCreatedMessage(orderMsg);

        clearCart(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("rid", rid);
        result.put("tradeNo", tradeNo);
        result.put("totalMoney", totalMoney);
        return result;
    }

    @Transactional
    public void handlePaymentSuccess(String tradeNo, String wxTradeNo, String timeEnd) {
        Trades trade = tradesRepository.findByTradeNo(tradeNo)
            .orElseThrow(() -> new RuntimeException("订单不存在"));
        
        if (trade.getState() == 0) {
            return;
        }

        PaymentMessage message = new PaymentMessage();
        message.setTradeNo(tradeNo);
        message.setWxTradeNo(wxTradeNo);
        message.setTotalMoney(trade.getTotalmoney());
        message.setRid(trade.getRid());
        message.setTimeEnd(timeEnd);
        messageProducer.sendPaymentSuccessMessage(message);
    }

    public List<OrderDTO> getUserOrders(Integer userId, Integer state) {
        List<Object[]> ridRecords;
        
        if (state == null) {
            ridRecords = tradesRepository.findDistinctRidsByCustomer(userId);
        } else {
            List<Trades> trades = tradesRepository.findByCustomerAndStateOrderByAddedDateDesc(userId, state);
            ridRecords = trades.stream()
                .map(t -> new Object[]{t.getRid(), t.getState(), t.getAddedDate(), t.getAddedTime()})
                .distinct()
                .collect(Collectors.toList());
        }

        List<OrderDTO> orders = new ArrayList<>();
        for (Object[] record : ridRecords) {
            Integer rid = (Integer) record[0];
            List<Trades> trades = tradesRepository.findByRid(rid);
            
            if (!trades.isEmpty()) {
                Trades first = trades.get(0);
                OrderDTO dto = new OrderDTO();
                dto.setRid(rid);
                dto.setTradeNo(first.getTradeNo());
                dto.setTotalMoney(first.getTotalmoney());
                dto.setState(first.getState());
                dto.setAddedDate(first.getAddedDate());
                dto.setAddedTime(first.getAddedTime());
                dto.setRoom(first.getRoom());
                dto.setInform(first.getInform());
                dto.setSellerId(first.getSeller());
                dto.setLocationId(first.getLocation());
                dto.setWxTradeNo(first.getWxtradeNo());

                List<OrderItemDTO> items = trades.stream().map(t -> {
                    OrderItemDTO item = new OrderItemDTO();
                    item.setItemId(t.getItem());
                    item.setPrice(t.getPrice());
                    item.setOrderNum(t.getOrderNum());
                    
                    itemsRepository.findById(t.getItem()).ifPresent(i -> {
                        item.setItemName(i.getIname());
                        item.setItemIcon(i.getIcon());
                    });
                    
                    return item;
                }).collect(Collectors.toList());
                dto.setItems(items);
                orders.add(dto);
            }
        }
        return orders;
    }

    public OrderDTO getOrderDetail(Integer rid) {
        List<Trades> trades = tradesRepository.findByRid(rid);
        if (trades.isEmpty()) {
            throw new RuntimeException("订单不存在");
        }

        Trades first = trades.get(0);
        OrderDTO dto = new OrderDTO();
        dto.setRid(rid);
        dto.setTradeNo(first.getTradeNo());
        dto.setTotalMoney(first.getTotalmoney());
        dto.setState(first.getState());
        dto.setAddedDate(first.getAddedDate());
        dto.setAddedTime(first.getAddedTime());
        dto.setRoom(first.getRoom());
        dto.setInform(first.getInform());
        dto.setSellerId(first.getSeller());
        dto.setLocationId(first.getLocation());
        dto.setWxTradeNo(first.getWxtradeNo());

        List<OrderItemDTO> items = trades.stream().map(t -> {
            OrderItemDTO item = new OrderItemDTO();
            item.setItemId(t.getItem());
            item.setPrice(t.getPrice());
            item.setOrderNum(t.getOrderNum());
            
            itemsRepository.findById(t.getItem()).ifPresent(i -> {
                item.setItemName(i.getIname());
                item.setItemIcon(i.getIcon());
            });
            
            return item;
        }).collect(Collectors.toList());
        dto.setItems(items);

        return dto;
    }

    private String generateTradeNo() {
        return "WX" + System.currentTimeMillis() + 
            String.format("%04d", new Random().nextInt(10000));
    }
}
