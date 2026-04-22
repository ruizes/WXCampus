package com.wxcampus.backend.repository;

import com.wxcampus.backend.entity.Incomes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface IncomesRepository extends JpaRepository<Incomes, Integer> {
    Optional<Incomes> findByMid(Integer mid);
}
