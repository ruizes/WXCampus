package com.wxcampus.backend.repository;

import com.wxcampus.backend.entity.Areas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface AreasRepository extends JpaRepository<Areas, Integer> {
    List<Areas> findByCity(String city);
    List<Areas> findByCityAndCollege(String city, String college);
    Optional<Areas> findByCityAndCollegeAndBuilding(String city, String college, String building);
    
    @Query("SELECT DISTINCT a.city FROM Areas a WHERE a.building <> '' ORDER BY a.city")
    List<String> findDistinctCities();
    
    @Query("SELECT DISTINCT a.college FROM Areas a WHERE a.city = ?1 AND a.college <> '' ORDER BY a.college")
    List<String> findDistinctCollegesByCity(String city);
    
    @Query("SELECT a FROM Areas a WHERE a.city = ?1 AND a.college = ?2 AND a.building <> '' ORDER BY a.building")
    List<Areas> findBuildingsByCityAndCollege(String city, String college);
    
    @Query("SELECT a FROM Areas a WHERE a.college LIKE %?1%")
    List<Areas> searchByCollege(String keyword);
    
    @Query("SELECT a FROM Areas a WHERE a.city LIKE %?1%")
    List<Areas> searchByCity(String keyword);
}
