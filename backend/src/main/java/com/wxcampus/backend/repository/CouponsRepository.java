package com.wxcampus.backend.repository;

import com.wxcampus.backend.entity.Coupons;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CouponsRepository extends JpaRepository<Coupons, Integer> {
}
