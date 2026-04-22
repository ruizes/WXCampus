package com.wxcampus.backend.dto;

import lombok.Data;

@Data
public class UserDTO {
    private Integer uid;
    private String tel;
    private String openid;
    private String headicon;
    private String name;
    private String room;
    private Integer locationId;
    private String itemsStar;
}

@Data
class LoginRequest {
    private String code;
}

@Data
class LoginResponse {
    private String token;
    private UserDTO user;
}

@Data
class UpdateProfileRequest {
    private String name;
    private String room;
    private String tel;
}
