package com.auth.center.service;

import com.auth.center.model.dto.RoleAssignDTO;
import com.auth.center.model.entity.SysRole;
import com.auth.center.model.vo.PermissionVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;
import java.util.Map;

public interface SysRoleService {

    List<SysRole> listAll(Map<String, Object> params);

    IPage<SysRole> pageRoles(Page<SysRole> page, Map<String, Object> params);

    SysRole createRole(SysRole role);

    SysRole updateRole(SysRole role);

    void deleteRole(Long roleId);

    List<Long> getRolePermissionIds(Long roleId);

    void assignPermissions(RoleAssignDTO dto);

    List<SysRole> getRoleTree();

    void setRoleExclusion(Long roleIdA, Long roleIdB);

    void removeRoleExclusion(Long roleIdA, Long roleIdB);

    List<Long> getRoleExclusionIds(Long roleId);
}
