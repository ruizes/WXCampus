package com.wxcampus.repository;

import com.wxcampus.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemRepository extends JpaRepository<Item, Integer> {
    List<Item> findByStatusAndLocationOrderByAddedDateDescAddedTimeDesc(Integer status, Integer location);
    List<Item> findByStatusAndLocationAndCategoryOrderByAddedDateDescAddedTimeDesc(Integer status, Integer location, Integer category);
    List<Item> findByPublisherOrderByAddedDateDescAddedTimeDesc(Integer publisher);
    List<Item> findByPublisherAndStatusOrderByAddedDateDescAddedTimeDesc(Integer publisher, Integer status);
    List<Item> findByStatusOrderByAddedDateDescAddedTimeDesc(Integer status);
    List<Item> findByStatusAndCategoryOrderByAddedDateDescAddedTimeDesc(Integer status, Integer category);
}
