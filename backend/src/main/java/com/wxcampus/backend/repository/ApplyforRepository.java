package com.wxcampus.backend.repository;

import com.wxcampus.backend.entity.Applyfor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ApplyforRepository extends JpaRepository<Applyfor, Integer> {
    List<Applyfor> findByStateOrderByAddedDTDesc(Integer state);
}
