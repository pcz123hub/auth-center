package com.auth.center.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.auth.center.exception.BusinessException;
import com.auth.center.mapper.SysPermissionMapper;
import com.auth.center.mapper.SysRolePermissionMapper;
import com.auth.center.mapper.SysUserRoleMapper;
import com.auth.center.model.entity.SysPermission;
import com.auth.center.model.entity.SysRolePermission;
import com.auth.center.model.vo.PermissionVO;
import com.auth.center.service.SysPermissionService;
import com.auth.center.utils.SecurityUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysPermissionServiceImpl implements SysPermissionService {

    private final SysPermissionMapper permissionMapper;
    private final SysRolePermissionMapper rolePermissionMapper;

    @Override
    public List<PermissionVO> getPermissionTree() {
        List<SysPermission> all = permissionMapper.selectList(
                new LambdaQueryWrapper<SysPermission>()
                        .eq(SysPermission::getDeleted, 0)
                        .orderByAsc(SysPermission::getSort));

        List<PermissionVO> voList = all.stream().map(this::convertToVO).collect(Collectors.toList());

        // 构建树
        Map<Long, List<PermissionVO>> childrenMap = voList.stream()
                .filter(v -> v.getParentId() != null && v.getParentId() != 0)
                .collect(Collectors.groupingBy(PermissionVO::getParentId));

        List<PermissionVO> roots = voList.stream()
                .filter(v -> v.getParentId() == null || v.getParentId() == 0)
                .sorted(Comparator.comparingInt(PermissionVO::getSort))
                .peek(v -> v.setChildren(childrenMap.getOrDefault(v.getId(), Collections.emptyList())))
                .collect(Collectors.toList());

        // 递归设置子节点
        roots.forEach(r -> setChildren(r, childrenMap));
        return roots;
    }

    @Override
    public SysPermission createPermission(SysPermission permission) {
        permission.setCreateBy(SecurityUtils.getCurrentUsername());
        permissionMapper.insert(permission);
        return permission;
    }

    @Override
    public SysPermission updatePermission(SysPermission permission) {
        permission.setUpdateBy(SecurityUtils.getCurrentUsername());
        permissionMapper.updateById(permission);
        return permissionMapper.selectById(permission.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePermission(Long permissionId) {
        // 检查是否有子节点
        Long childCount = permissionMapper.selectCount(
                new LambdaQueryWrapper<SysPermission>()
                        .eq(SysPermission::getParentId, permissionId)
                        .eq(SysPermission::getDeleted, 0));
        if (childCount > 0) {
            throw new BusinessException(400, "存在子菜单/权限，无法删除");
        }
        permissionMapper.deleteById(permissionId);
        // 删除角色-权限关联
        rolePermissionMapper.delete(
                new LambdaQueryWrapper<SysRolePermission>()
                        .eq(SysRolePermission::getPermissionId, permissionId));
    }

    @Override
    public SysPermission getById(Long id) {
        return permissionMapper.selectById(id);
    }

    private PermissionVO convertToVO(SysPermission p) {
        PermissionVO vo = new PermissionVO();
        vo.setId(p.getId());
        vo.setParentId(p.getParentId());
        vo.setPermName(p.getPermName());
        vo.setPermCode(p.getPermCode());
        vo.setPermType(p.getPermType());
        vo.setPath(p.getPath());
        vo.setComponent(p.getComponent());
        vo.setIcon(p.getIcon());
        vo.setPerms(p.getPerms());
        vo.setSort(p.getSort());
        vo.setVisible(p.getVisible());
        vo.setStatus(p.getStatus());
        vo.setRemark(p.getRemark());
        return vo;
    }

    private void setChildren(PermissionVO parent, Map<Long, List<PermissionVO>> childrenMap) {
        List<PermissionVO> children = childrenMap.getOrDefault(parent.getId(), Collections.emptyList());
        children.sort(Comparator.comparingInt(PermissionVO::getSort));
        parent.setChildren(children);
        children.forEach(c -> setChildren(c, childrenMap));
    }
}
