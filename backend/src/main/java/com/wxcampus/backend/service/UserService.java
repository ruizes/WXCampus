package com.wxcampus.backend.service;

import com.alibaba.fastjson.JSONObject;
import com.wxcampus.backend.dto.*;
import com.wxcampus.backend.entity.*;
import com.wxcampus.backend.repository.*;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final ItemsRepository itemsRepository;
    private final AreasRepository areasRepository;
    private final TradesRepository tradesRepository;
    private final AdvicesRepository advicesRepository;
    private final ApplyforRepository applyforRepository;

    @Value("${wechat.app-id}")
    private String appId;

    @Value("${wechat.app-secret}")
    private String appSecret;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    private final RestTemplate restTemplate = new RestTemplate();

    public LoginResponse login(String code) {
        String url = "https://api.weixin.qq.com/sns/oauth2/access_token" +
            "?appid=" + appId +
            "&secret=" + appSecret +
            "&code=" + code +
            "&grant_type=authorization_code";

        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        JSONObject json = JSONObject.parseObject(response.getBody());

        if (json.getString("errcode") != null) {
            throw new RuntimeException("微信登录失败: " + json.getString("errmsg"));
        }

        String openid = json.getString("openid");
        String accessToken = json.getString("access_token");

        User user = userRepository.findByOpenid(openid).orElseGet(() -> {
            User newUser = new User();
            newUser.setOpenid(openid);
            newUser.setTel("");
            newUser.setPassword("");
            newUser.setHeadicon("");
            newUser.setItemsStar("");
            newUser.setLocationId(1);
            newUser.setRegisterDate(LocalDate.now());
            newUser.setRegisterTime(LocalTime.now());
            return userRepository.save(newUser);
        });

        if (user.getHeadicon() == null || user.getHeadicon().isEmpty()) {
            String userInfoUrl = "https://api.weixin.qq.com/sns/userinfo" +
                "?access_token=" + accessToken +
                "&openid=" + openid +
                "&lang=zh_CN";
            
            ResponseEntity<String> userInfoResponse = restTemplate.getForEntity(userInfoUrl, String.class);
            JSONObject userInfo = JSONObject.parseObject(userInfoResponse.getBody());
            
            if (userInfo.getString("errcode") == null) {
                user.setHeadicon(userInfo.getString("headimgurl"));
                userRepository.save(user);
            }
        }

        String token = generateToken(user.getUid());

        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setToken(token);
        loginResponse.setUser(toUserDTO(user));

        return loginResponse;
    }

    public UserDTO getUserInfo(Integer userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        return toUserDTO(user);
    }

    @Transactional
    public UserDTO updateProfile(Integer userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        if (request.getName() != null) {
            user.setName(request.getName());
        }
        if (request.getRoom() != null) {
            user.setRoom(request.getRoom());
        }
        if (request.getTel() != null) {
            user.setTel(request.getTel());
        }
        
        userRepository.save(user);
        return toUserDTO(user);
    }

    @Transactional
    public void addItemStar(Integer userId, Integer itemId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        String itemsStar = user.getItemsStar();
        if (itemsStar == null) {
            itemsStar = "";
        }
        
        if (itemsStar.contains(itemId + ";")) {
            throw new RuntimeException("您已收藏该商品");
        }
        
        itemsStar += itemId + ";";
        user.setItemsStar(itemsStar);
        userRepository.save(user);
    }

    @Transactional
    public void removeItemStar(Integer userId, Integer itemId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        String itemsStar = user.getItemsStar();
        if (itemsStar == null || !itemsStar.contains(itemId + ";")) {
            throw new RuntimeException("您未收藏该商品");
        }
        
        itemsStar = itemsStar.replace(itemId + ";", "");
        user.setItemsStar(itemsStar);
        userRepository.save(user);
    }

    public List<ItemDTO> getItemStars(Integer userId, Integer areaId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        String itemsStar = user.getItemsStar();
        if (itemsStar == null || itemsStar.isEmpty()) {
            return new ArrayList<>();
        }
        
        String[] itemIds = itemsStar.split(";");
        List<ItemDTO> result = new ArrayList<>();
        
        for (String idStr : itemIds) {
            if (idStr.isEmpty()) continue;
            
            try {
                Integer itemId = Integer.parseInt(idStr);
                itemsRepository.findById(itemId).ifPresent(item -> {
                    areasRepository.findById(areaId).ifPresent(area -> {
                        ItemDTO dto = new ItemDTO();
                        dto.setIid(item.getIid());
                        dto.setIname(item.getIname());
                        dto.setIcon(item.getIcon());
                        dto.setCategory(item.getCategory());
                        dto.setRealPrice(item.getRealPrice());
                        dto.setCost(item.getCost());
                        
                        itemsRepository.findById(itemId).ifPresent(i -> {
                            dto.setIid(i.getIid());
                            dto.setIname(i.getIname());
                            dto.setIcon(i.getIcon());
                        });
                        
                        result.add(dto);
                    });
                });
            } catch (NumberFormatException e) {
                log.warn("无效的商品ID: {}", idStr);
            }
        }
        
        return result;
    }

    @Transactional
    public void submitAdvice(Integer userId, Integer areaId, String type, String content) {
        Advices advice = new Advices();
        advice.setUid(userId);
        advice.setLocation(areaId);
        advice.setType(type);
        advice.setContent(content);
        advice.setAddedDate(LocalDate.now());
        advice.setAddedTime(LocalTime.now());
        advicesRepository.save(advice);
    }

    @Transactional
    public void applyForShop(String name, String tel, String city, String college, String building, String vcode) {
        Applyfor apply = new Applyfor();
        apply.setName(name);
        apply.setTel(tel);
        apply.setCity(city);
        apply.setCollege(college);
        apply.setBuilding(building);
        apply.setState(0);
        apply.setAddedDT(new java.sql.Timestamp(System.currentTimeMillis()));
        applyforRepository.save(apply);
    }

    public Integer validateToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
            Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
            
            return claims.get("userId", Integer.class);
        } catch (JwtException e) {
            throw new RuntimeException("无效的Token");
        }
    }

    private String generateToken(Integer userId) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
            .claim("userId", userId)
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
            .signWith(key, SignatureAlgorithm.HS256)
            .compact();
    }

    private UserDTO toUserDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setUid(user.getUid());
        dto.setTel(user.getTel());
        dto.setOpenid(user.getOpenid());
        dto.setHeadicon(user.getHeadicon());
        dto.setName(user.getName());
        dto.setRoom(user.getRoom());
        dto.setLocationId(user.getLocationId());
        dto.setItemsStar(user.getItemsStar());
        return dto;
    }
}
