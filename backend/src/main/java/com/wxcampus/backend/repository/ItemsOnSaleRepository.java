package com.wxcampus.backend.repository;

import com.wxcampus.backend.entity.ItemsOnSale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ItemsOnSaleRepository extends JpaRepository<ItemsOnSale, Integer> {
    List<ItemsOnSale> findByLocationIdAndIsonsaleTrue(Integer locationId);
    Optional<ItemsOnSale> findByItemIdAndLocationIdAndIsonsaleTrue(Integer itemId, Integer locationId);
    
    @Query("SELECT ios FROM ItemsOnSale ios JOIN Items i ON ios.itemId = i.iid WHERE ios.locationId = ?1 AND ios.isonsale = true AND i.category = ?2")
    List<ItemsOnSale> findByLocationAndCategory(Integer locationId, String category);
}
