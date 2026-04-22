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
