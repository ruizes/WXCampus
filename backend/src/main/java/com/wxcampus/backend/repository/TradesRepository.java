package com.wxcampus.backend.repository;

import com.wxcampus.backend.entity.Trades;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TradesRepository extends JpaRepository<Trades, Integer> {
    List<Trades> findByCustomerOrderByAddedDateDesc(Integer customerId);
    List<Trades> findByCustomerAndStateOrderByAddedDateDesc(Integer customerId, Integer state);
    List<Trades> findByRid(Integer rid);
    Optional<Trades> findByTradeNo(String tradeNo);
    
    @Query("SELECT MAX(t.rid) FROM Trades t")
    Integer findMaxRid();
    
    @Query("SELECT DISTINCT t.rid, t.state, t.addedDate, t.addedTime FROM Trades t WHERE t.customer = ?1 AND t.state != 2 ORDER BY t.addedDate DESC, t.addedTime DESC")
    List<Object[]> findDistinctRidsByCustomer(Integer customerId);
}
