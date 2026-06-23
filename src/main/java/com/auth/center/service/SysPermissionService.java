package com.auth.center.service;

import com.auth.center.model.entity.SysPermission;
import com.auth.center.model.vo.PermissionVO;

import java.util.List;

public interface SysPermissionService {

    /**
     * 获取权限树（菜单树）
     */
    List<PermissionVO> getPermissionTree();

    /**
     * 创建权限/菜单
     */
    SysPermission createPermission(SysPermission permission);

    /**
     * 更新权限/菜单
     */
    SysPermission updatePermission(SysPermission permission);

    /**
     * 删除权限/菜单
     */
    void deletePermission(Long permissionId);

    /**
     * 根据权限ID获取详情
     */
    SysPermission getById(Long id);
}
