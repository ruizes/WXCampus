package com.wxcampus.backend.repository;

import com.wxcampus.backend.entity.Items;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ItemsRepository extends JpaRepository<Items, Integer> {
    @Query("SELECT DISTINCT i.category FROM Items i")
    List<String> findDistinctCategories();
    
    @Query("SELECT i FROM Items i WHERE i.iname LIKE %?1%")
    List<Items> searchByName(String keyword);
}
