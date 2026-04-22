package com.wxcampus.backend.repository;

import com.wxcampus.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByOpenid(String openid);
    Optional<User> findByTel(String tel);
    boolean existsByTel(String tel);
}
