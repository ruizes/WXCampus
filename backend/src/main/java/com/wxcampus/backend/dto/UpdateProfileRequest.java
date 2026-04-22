package com.wxcampus.backend.dto;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String name;
    private String room;
    private String tel;
}
