package com.wxcampus.backend.repository;

import com.wxcampus.backend.entity.Advices;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AdvicesRepository extends JpaRepository<Advices, Integer> {
    List<Advices> findByUidOrderByAddedDateDescAddedTimeDesc(Integer uid);
    List<Advices> findByLocationOrderByAddedDateDescAddedTimeDesc(Integer locationId);
}
