package com.auth.center.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RoleCreateDTO {
    @NotBlank(message = "角色编码不能为空")
    private String roleCode;

    @NotBlank(message = "角色名称不能为空")
    private String roleName;

    private Long parentId = 0L;
    private Integer roleSort = 0;
    private Integer status = 1;
    private String remark;
}
