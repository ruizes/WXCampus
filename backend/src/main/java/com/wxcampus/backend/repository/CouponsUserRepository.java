package com.wxcampus.backend.repository;

import com.wxcampus.backend.entity.CouponsUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CouponsUserRepository extends JpaRepository<CouponsUser, Integer> {
}
