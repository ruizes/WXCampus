package com.wxcampus.backend.repository;

import com.wxcampus.backend.entity.CouponsUse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CouponsUseRepository extends JpaRepository<CouponsUse, Integer> {
}
