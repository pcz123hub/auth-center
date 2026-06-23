package com.auth.center.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class RoleAssignDTO {
    @NotNull(message = "角色ID不能为空")
    private Long roleId;

    @NotNull(message = "权限ID列表不能为空")
    private List<Long> permissionIds;
}
