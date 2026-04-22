package com.wxcampus.backend.repository;

import com.wxcampus.backend.entity.Applyincome;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ApplyincomeRepository extends JpaRepository<Applyincome, Integer> {
    List<Applyincome> findByStateOrderByAddedDTDesc(Integer state);
}
