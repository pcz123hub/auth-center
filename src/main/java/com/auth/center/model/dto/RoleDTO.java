package com.auth.center.model.dto;

import lombok.Data;

@Data
class RoleUpdateDTO {
    private Long id;
    private String roleName;
    private Long parentId;
    private Integer roleSort;
    private Integer status;
    private String remark;
}
