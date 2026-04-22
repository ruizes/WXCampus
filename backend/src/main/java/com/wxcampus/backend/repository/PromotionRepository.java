package com.wxcampus.backend.repository;

import com.wxcampus.backend.entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Integer> {
    List<Promotion> findByIsshowTrueOrderByAddedDTDesc();
    List<Promotion> findByLocationAndIsshowTrueOrderByAddedDTDesc(Integer location);
}
