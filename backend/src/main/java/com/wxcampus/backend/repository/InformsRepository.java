package com.wxcampus.backend.repository;

import com.wxcampus.backend.entity.Informs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface InformsRepository extends JpaRepository<Informs, Integer> {
    List<Informs> findByTosOrderByAddedDTDesc(Integer tos);
}
