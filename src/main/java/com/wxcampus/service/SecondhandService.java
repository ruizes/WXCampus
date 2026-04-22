package com.wxcampus.service;

import com.wxcampus.entity.Category;
import com.wxcampus.entity.Item;
import com.wxcampus.entity.Negotiation;
import com.wxcampus.entity.Order;
import com.wxcampus.entity.Message;
import com.wxcampus.repository.CategoryRepository;
import com.wxcampus.repository.ItemRepository;
import com.wxcampus.repository.NegotiationRepository;
import com.wxcampus.repository.OrderRepository;
import com.wxcampus.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class SecondhandService {

    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private ItemRepository itemRepository;
    
    @Autowired
    private NegotiationRepository negotiationRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private MessageRepository messageRepository;

    public List<Category> getAllActiveCategories() {
        return categoryRepository.findByStatusOrderBySortAsc(1);
    }

    public List<Item> getActiveItems(Integer categoryId) {
        if (categoryId != null && categoryId > 0) {
            return itemRepository.findByStatusAndCategoryOrderByAddedDateDescAddedTimeDesc(1, categoryId);
        }
        return itemRepository.findByStatusOrderByAddedDateDescAddedTimeDesc(1);
    }

    public Optional<Item> getItemById(Integer id) {
        Optional<Item> itemOpt = itemRepository.findById(id);
        if (itemOpt.isPresent()) {
            Item item = itemOpt.get();
            item.setViewCount(item.getViewCount() + 1);
            itemRepository.save(item);
        }
        return itemOpt;
    }

    @Transactional
    public Item publishItem(Item item) {
        item.setStatus(1);
        item.setViewCount(0);
        item.setAddedDate(LocalDate.now());
        item.setAddedTime(LocalTime.now());
        if (item.getCurrentPrice() == null) {
            item.setCurrentPrice(item.getPrice());
        }
        if (item.getIsNegotiable() == null) {
            item.setIsNegotiable(1);
        }
        if (item.getCondition() == null) {
            item.setCondition("Slightly Used");
        }
        if (item.getLocation() == null) {
            item.setLocation(1);
        }
        if (item.getPublisher() == null) {
            item.setPublisher(1);
        }
        return itemRepository.save(item);
    }

    @Transactional
    public Item updateItem(Item item) {
        item.setUpdatedDate(LocalDate.now());
        item.setUpdatedTime(LocalTime.now());
        return itemRepository.save(item);
    }

    public List<Item> getMyItems(Integer publisherId, Integer status) {
        if (status != null && status >= 0) {
            return itemRepository.findByPublisherAndStatusOrderByAddedDateDescAddedTimeDesc(publisherId, status);
        }
        return itemRepository.findByPublisherOrderByAddedDateDescAddedTimeDesc(publisherId);
    }

    @Transactional
    public Negotiation createNegotiation(Integer itemId, Integer buyerId, BigDecimal offerPrice, String message) {
        Optional<Item> itemOpt = itemRepository.findById(itemId);
        if (!itemOpt.isPresent()) {
            return null;
        }
        
        Item item = itemOpt.get();
        
        List<Negotiation> existing = negotiationRepository.findByItemIdAndBuyerIdAndStatus(itemId, buyerId, 0);
        if (!existing.isEmpty()) {
            return null;
        }
        
        Negotiation negotiation = new Negotiation();
        negotiation.setItemId(itemId);
        negotiation.setBuyerId(buyerId);
        negotiation.setSellerId(item.getPublisher());
        negotiation.setOfferPrice(offerPrice);
        negotiation.setOriginalPrice(item.getCurrentPrice());
        negotiation.setStatus(0);
        negotiation.setMessage(message);
        negotiation.setAddedDate(LocalDate.now());
        negotiation.setAddedTime(LocalTime.now());
        
        return negotiationRepository.save(negotiation);
    }

    public List<Negotiation> getMyNegotiationsAsBuyer(Integer buyerId) {
        return negotiationRepository.findByBuyerIdOrderByAddedDateDescAddedTimeDesc(buyerId);
    }

    public List<Negotiation> getMyNegotiationsAsSeller(Integer sellerId) {
        return negotiationRepository.findBySellerIdOrderByAddedDateDescAddedTimeDesc(sellerId);
    }

    public List<Negotiation> getPendingNegotiationsForItem(Integer itemId) {
        return negotiationRepository.findByItemIdAndStatusOrderByAddedDateDescAddedTimeDesc(itemId, 0);
    }

    @Transactional
    public Negotiation handleNegotiation(Integer negotiationId, Integer sellerId, Integer action, String reply) {
        Optional<Negotiation> negOpt = negotiationRepository.findById(negotiationId);
        if (!negOpt.isPresent()) {
            return null;
        }
        
        Negotiation negotiation = negOpt.get();
        if (!negotiation.getSellerId().equals(sellerId) || negotiation.getStatus() != 0) {
            return null;
        }
        
        negotiation.setStatus(action == 1 ? 1 : 2);
        negotiation.setReplyMessage(reply);
        negotiation.setReplyDate(LocalDate.now());
        negotiation.setReplyTime(LocalTime.now());
        
        return negotiationRepository.save(negotiation);
    }

    @Transactional
    public Order createOrder(Integer itemId, Integer buyerId, Integer negotiationId, String contactWay, String meetingPlace, String buyerMessage) {
        Optional<Item> itemOpt = itemRepository.findById(itemId);
        if (!itemOpt.isPresent()) {
            return null;
        }
        
        Item item = itemOpt.get();
        if (item.getStatus() != 1) {
            return null;
        }
        
        BigDecimal price = item.getCurrentPrice();
        
        if (negotiationId != null && negotiationId > 0) {
            Optional<Negotiation> negOpt = negotiationRepository.findById(negotiationId);
            if (negOpt.isPresent() && negOpt.get().getStatus() == 1) {
                price = negOpt.get().getOfferPrice();
            }
        }
        
        item.setStatus(2);
        itemRepository.save(item);
        
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setItemId(itemId);
        order.setBuyerId(buyerId);
        order.setSellerId(item.getPublisher());
        order.setNegotiationId(negotiationId);
        order.setItemName(item.getTitle());
        order.setItemImage(item.getImages());
        order.setPrice(price);
        order.setLocation(item.getLocation());
        order.setContactWay(contactWay);
        order.setMeetingPlace(meetingPlace);
        order.setBuyerMessage(buyerMessage);
        order.setStatus(0);
        order.setAddedDate(LocalDate.now());
        order.setAddedTime(LocalTime.now());
        
        return orderRepository.save(order);
    }

    public Optional<Order> getOrderById(Integer orderId) {
        return orderRepository.findById(orderId);
    }

    public List<Order> getMyOrdersAsBuyer(Integer buyerId, Integer status) {
        if (status != null && status >= 0) {
            return orderRepository.findByBuyerIdAndStatusOrderByAddedDateDescAddedTimeDesc(buyerId, status);
        }
        return orderRepository.findByBuyerIdOrderByAddedDateDescAddedTimeDesc(buyerId);
    }

    public List<Order> getMyOrdersAsSeller(Integer sellerId, Integer status) {
        if (status != null && status >= 0) {
            return orderRepository.findBySellerIdAndStatusOrderByAddedDateDescAddedTimeDesc(sellerId, status);
        }
        return orderRepository.findBySellerIdOrderByAddedDateDescAddedTimeDesc(sellerId);
    }

    @Transactional
    public Order updateOrderStatus(Integer orderId, Integer userId, Integer newStatus, String cancelReason) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (!orderOpt.isPresent()) {
            return null;
        }
        
        Order order = orderOpt.get();
        boolean isBuyer = order.getBuyerId().equals(userId);
        boolean isSeller = order.getSellerId().equals(userId);
        
        if (!isBuyer && !isSeller) {
            return null;
        }
        
        if (newStatus == 1 && isSeller && order.getStatus() == 0) {
            order.setStatus(1);
            order.setConfirmedDate(LocalDate.now());
            order.setConfirmedTime(LocalTime.now());
        } else if (newStatus == 2 && isBuyer && (order.getStatus() == 1)) {
            order.setStatus(2);
            order.setInspectedDate(LocalDate.now());
            order.setInspectedTime(LocalTime.now());
        } else if (newStatus == 3 && isBuyer && (order.getStatus() == 1 || order.getStatus() == 2)) {
            order.setStatus(3);
            order.setCompletedDate(LocalDate.now());
            order.setCompletedTime(LocalTime.now());
            
            Optional<Item> itemOpt = itemRepository.findById(order.getItemId());
            if (itemOpt.isPresent()) {
                Item item = itemOpt.get();
                item.setStatus(3);
                itemRepository.save(item);
            }
        } else if (newStatus == 4) {
            order.setStatus(4);
            order.setCanceledDate(LocalDate.now());
            order.setCanceledTime(LocalTime.now());
            order.setCancelReason(cancelReason);
            
            Optional<Item> itemOpt = itemRepository.findById(order.getItemId());
            if (itemOpt.isPresent()) {
                Item item = itemOpt.get();
                item.setStatus(1);
                itemRepository.save(item);
            }
        } else {
            return null;
        }
        
        return orderRepository.save(order);
    }

    public List<Message> getMessagesForOrder(Integer orderId) {
        return messageRepository.findByOrderIdOrderByAddedDateAscAddedTimeAsc(orderId);
    }

    @Transactional
    public Message sendMessage(Integer orderId, Integer senderId, String content) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (!orderOpt.isPresent()) {
            return null;
        }
        
        Order order = orderOpt.get();
        boolean isBuyer = order.getBuyerId().equals(senderId);
        boolean isSeller = order.getSellerId().equals(senderId);
        
        if (!isBuyer && !isSeller) {
            return null;
        }
        
        Integer receiverId = isBuyer ? order.getSellerId() : order.getBuyerId();
        
        Message message = new Message();
        message.setOrderId(orderId);
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContent(content);
        message.setType(0);
        message.setIsRead(0);
        message.setAddedDate(LocalDate.now());
        message.setAddedTime(LocalTime.now());
        
        return messageRepository.save(message);
    }

    public Optional<Category> getCategoryById(Integer categoryId) {
        return categoryRepository.findById(categoryId);
    }

    private String generateOrderNo() {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String datePart = LocalDate.now().format(dateFormatter).substring(0, 8) + 
                          LocalTime.now().format(DateTimeFormatter.ofPattern("HHmmss"));
        
        Random random = new Random();
        StringBuilder randomPart = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            randomPart.append(random.nextInt(10));
        }
        
        return "SH" + datePart + randomPart.toString();
    }
}
