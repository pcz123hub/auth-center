package com.auth.center.model.dto;

import lombok.Data;

@Data
class UserUpdateDTO {
    private Long id;
    private String realName;
    private String nickname;
    private String email;
    private String phone;
    private Integer status;
}
