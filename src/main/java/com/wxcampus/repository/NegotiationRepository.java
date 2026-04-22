package com.wxcampus.repository;

import com.wxcampus.entity.Negotiation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NegotiationRepository extends JpaRepository<Negotiation, Integer> {
    List<Negotiation> findByBuyerIdOrderByAddedDateDescAddedTimeDesc(Integer buyerId);
    List<Negotiation> findBySellerIdOrderByAddedDateDescAddedTimeDesc(Integer sellerId);
    List<Negotiation> findByItemIdAndBuyerIdAndStatus(Integer itemId, Integer buyerId, Integer status);
    List<Negotiation> findByItemIdAndStatusOrderByAddedDateDescAddedTimeDesc(Integer itemId, Integer status);
}
