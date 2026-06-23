package com.auth.center.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.auth.center.enums.ResultCode;
import com.auth.center.exception.BusinessException;
import com.auth.center.mapper.*;
import com.auth.center.model.dto.RoleAssignDTO;
import com.auth.center.model.entity.*;
import com.auth.center.model.vo.PermissionVO;
import com.auth.center.service.SysRoleService;
import com.auth.center.utils.SecurityUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl implements SysRoleService {

    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;
    private final SysRolePermissionMapper rolePermissionMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleExclusionMapper roleExclusionMapper;

    @Override
    public List<SysRole> listAll(Map<String, Object> params) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getDeleted, 0);
        if (params != null) {
            String roleCode = (String) params.get("roleCode");
            if (roleCode != null) wrapper.like(SysRole::getRoleCode, roleCode);
            String roleName = (String) params.get("roleName");
            if (roleName != null) wrapper.like(SysRole::getRoleName, roleName);
            Integer status = (Integer) params.get("status");
            if (status != null) wrapper.eq(SysRole::getStatus, status);
        }
        wrapper.orderByAsc(SysRole::getRoleSort);
        return roleMapper.selectList(wrapper);
    }

    @Override
    public IPage<SysRole> pageRoles(Page<SysRole> page, Map<String, Object> params) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getDeleted, 0);
        if (params != null) {
            String roleCode = (String) params.get("roleCode");
            if (StrUtil.isNotBlank(roleCode)) wrapper.like(SysRole::getRoleCode, roleCode);
            String roleName = (String) params.get("roleName");
            if (StrUtil.isNotBlank(roleName)) wrapper.like(SysRole::getRoleName, roleName);
            Object statusObj = params.get("status");
            if (statusObj != null) {
                Integer status = statusObj instanceof Integer ? (Integer) statusObj
                        : Integer.parseInt((String) statusObj);
                wrapper.eq(SysRole::getStatus, status);
            }
        }
        wrapper.orderByAsc(SysRole::getRoleSort);
        return roleMapper.selectPage(page, wrapper);
    }

    @Override
    public SysRole createRole(SysRole role) {
        // 检查编码唯一
        Long count = roleMapper.selectCount(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getRoleCode, role.getRoleCode())
                        .eq(SysRole::getDeleted, 0));
        if (count > 0) {
            throw new BusinessException(ResultCode.ROLE_ALREADY_EXISTS);
        }
        role.setCreateBy(SecurityUtils.getCurrentUsername());
        roleMapper.insert(role);
        return role;
    }

    @Override
    public SysRole updateRole(SysRole role) {
        SysRole existing = roleMapper.selectById(role.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.ROLE_NOT_FOUND);
        }
        role.setUpdateBy(SecurityUtils.getCurrentUsername());
        roleMapper.updateById(role);
        return roleMapper.selectById(role.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long roleId) {
        if (roleId == 1L) {
            throw new BusinessException(ResultCode.FAILED.getCode(), "不能删除超级管理员角色");
        }
        // 检查是否被用户使用
        List<Long> userIds = roleMapper.selectUserIdsByRoleId(roleId);
        if (CollUtil.isNotEmpty(userIds)) {
            throw new BusinessException(ResultCode.ROLE_IN_USE);
        }
        roleMapper.deleteById(roleId);
        // 删除关联
        rolePermissionMapper.delete(
                new LambdaQueryWrapper<SysRolePermission>().eq(SysRolePermission::getRoleId, roleId));
        roleExclusionMapper.delete(
                new LambdaQueryWrapper<SysRoleExclusion>()
                        .eq(SysRoleExclusion::getRoleIdA, roleId)
                        .or().eq(SysRoleExclusion::getRoleIdB, roleId));
    }

    @Override
    public List<Long> getRolePermissionIds(Long roleId) {
        return roleMapper.selectPermIdsByRoleId(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignPermissions(RoleAssignDTO dto) {
        Long roleId = dto.getRoleId();
        List<Long> permIds = dto.getPermissionIds();

        // 删除旧关联
        rolePermissionMapper.delete(
                new LambdaQueryWrapper<SysRolePermission>().eq(SysRolePermission::getRoleId, roleId));

        // 插入新关联
        if (CollUtil.isNotEmpty(permIds)) {
            List<SysRolePermission> list = permIds.stream()
                    .map(pid -> {
                        SysRolePermission rp = new SysRolePermission();
                        rp.setRoleId(roleId);
                        rp.setPermissionId(pid);
                        return rp;
                    }).collect(Collectors.toList());
            list.forEach(rolePermissionMapper::insert);
        }

        // 清理该角色下所有用户的缓存
        List<Long> userIds = roleMapper.selectUserIdsByRoleId(roleId);
        userIds.forEach(uid -> {
            cn.dev33.satoken.stp.StpUtil.kickout(uid);
            log.info("角色权限变更，用户[{}]已强制下线", uid);
        });
    }

    @Override
    public List<SysRole> getRoleTree() {
        return roleMapper.selectList(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getDeleted, 0)
                        .orderByAsc(SysRole::getRoleSort));
    }

    @Override
    public void setRoleExclusion(Long roleIdA, Long roleIdB) {
        // 检查是否存在
        Long count = roleExclusionMapper.selectCount(
                new LambdaQueryWrapper<SysRoleExclusion>()
                        .eq(SysRoleExclusion::getRoleIdA, roleIdA)
                        .eq(SysRoleExclusion::getRoleIdB, roleIdB));
        if (count > 0) return;

        SysRoleExclusion exclusion = new SysRoleExclusion();
        exclusion.setRoleIdA(roleIdA);
        exclusion.setRoleIdB(roleIdB);
        roleExclusionMapper.insert(exclusion);
    }

    @Override
    public void removeRoleExclusion(Long roleIdA, Long roleIdB) {
        roleExclusionMapper.delete(
                new LambdaQueryWrapper<SysRoleExclusion>()
                        .eq(SysRoleExclusion::getRoleIdA, roleIdA)
                        .eq(SysRoleExclusion::getRoleIdB, roleIdB));
    }

    @Override
    public List<Long> getRoleExclusionIds(Long roleId) {
        List<SysRoleExclusion> list = roleExclusionMapper.selectList(
                new LambdaQueryWrapper<SysRoleExclusion>()
                        .eq(SysRoleExclusion::getRoleIdA, roleId)
                        .or().eq(SysRoleExclusion::getRoleIdB, roleId));
        Set<Long> ids = new HashSet<>();
        for (SysRoleExclusion e : list) {
            if (e.getRoleIdA().equals(roleId)) ids.add(e.getRoleIdB());
            if (e.getRoleIdB().equals(roleId)) ids.add(e.getRoleIdA());
        }
        return new ArrayList<>(ids);
    }
}
