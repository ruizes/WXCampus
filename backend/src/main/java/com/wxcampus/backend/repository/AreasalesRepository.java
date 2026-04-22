package com.wxcampus.backend.repository;

import com.wxcampus.backend.entity.Areasales;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface AreasalesRepository extends JpaRepository<Areasales, Integer> {
    Optional<Areasales> findByItemAndLocationAndMonth(Integer itemId, Integer locationId, String month);
    List<Areasales> findByLocationAndMonth(Integer locationId, String month);
}
