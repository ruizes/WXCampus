package com.wxcampus.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer uid;
    
    @Column(nullable = false)
    private String tel;
    
    @Column(nullable = false)
    private String password;
    
    @Column(nullable = false)
    private String openid;
    
    @Column(nullable = false)
    private String headicon;
    
    private String name;
    private String room;
    
    @Column(name = "location")
    private Integer locationId;
    
    @Column(name = "itemsStar")
    private String itemsStar;
    
    @Column(name = "registerDate", nullable = false)
    private LocalDate registerDate;
    
    @Column(name = "registerTime", nullable = false)
    private LocalTime registerTime;
}
