package com.wxcampus.backend.repository;

import com.wxcampus.backend.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Integer> {
    List<Promotion> findByIsshowTrueOrderByAddedDTDesc();
    List<Promotion> findByLocationAndIsshowTrueOrderByAddedDTDesc(Integer location);
}

@Repository
interface AdvertisementRepository extends JpaRepository<Advertisement, Integer> {
    List<Advertisement> findAllByOrderByAddedDateDescAddedTimeDesc();
}

@Repository
interface InformsRepository extends JpaRepository<Informs, Integer> {
    List<Informs> findByTosOrderByAddedDTDesc(Integer tos);
}

@Repository
interface IncomesRepository extends JpaRepository<Incomes, Integer> {
    Optional<Incomes> findByMid(Integer mid);
}

@Repository
interface AreasalesRepository extends JpaRepository<Areasales, Integer> {
    Optional<Areasales> findByItemAndLocationAndMonth(Integer itemId, Integer locationId, String month);
    List<Areasales> findByLocationAndMonth(Integer locationId, String month);
}

@Repository
interface AdvicesRepository extends JpaRepository<Advices, Integer> {
    List<Advices> findByUidOrderByAddedDateDescAddedTimeDesc(Integer uid);
    List<Advices> findByLocationOrderByAddedDateDescAddedTimeDesc(Integer locationId);
}

@Repository
interface ApplyforRepository extends JpaRepository<Applyfor, Integer> {
    List<Applyfor> findByStateOrderByAddedDTDesc(Integer state);
}

@Repository
interface ApplyincomeRepository extends JpaRepository<Applyincome, Integer> {
    List<Applyincome> findByStateOrderByAddedDTDesc(Integer state);
}
