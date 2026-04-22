package com.wxcampus.backend.repository;

import com.wxcampus.backend.entity.Ingoods;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IngoodsRepository extends JpaRepository<Ingoods, Integer> {
}
