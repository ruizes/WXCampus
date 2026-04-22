package com.wxcampus.backend.repository;

import com.wxcampus.backend.entity.Managers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ManagersRepository extends JpaRepository<Managers, Integer> {
    Optional<Managers> findByTel(String tel);
    Optional<Managers> findByLocationId(Integer locationId);
    boolean existsByTel(String tel);
}
