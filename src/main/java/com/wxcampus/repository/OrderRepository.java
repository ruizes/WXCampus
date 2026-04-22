package com.wxcampus.repository;

import com.wxcampus.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {
    List<Order> findByBuyerIdOrderByAddedDateDescAddedTimeDesc(Integer buyerId);
    List<Order> findBySellerIdOrderByAddedDateDescAddedTimeDesc(Integer sellerId);
    List<Order> findByBuyerIdAndStatusOrderByAddedDateDescAddedTimeDesc(Integer buyerId, Integer status);
    List<Order> findBySellerIdAndStatusOrderByAddedDateDescAddedTimeDesc(Integer sellerId, Integer status);
}
