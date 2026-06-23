package com.auth.center.controller;

import com.auth.center.annotation.AuditLog;
import com.auth.center.annotation.CheckPermission;
import com.auth.center.model.dto.RoleAssignDTO;
import com.auth.center.model.entity.SysRole;
import com.auth.center.model.vo.R;
import com.auth.center.service.SysRoleService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/role")
@RequiredArgsConstructor
@CheckPermission("sys:role:list")
public class RoleController {

    private final SysRoleService roleService;

    @GetMapping("/list")
    public R<List<SysRole>> list(@RequestParam(required = false) Map<String, Object> params) {
        return R.success(roleService.listAll(params));
    }

    @GetMapping("/page")
    public R<IPage<SysRole>> page(@RequestParam(defaultValue = "1") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam(required = false) Map<String, Object> params) {
        Page<SysRole> pageInfo = new Page<>(page, size);
        return R.success(roleService.pageRoles(pageInfo, params));
    }

    @GetMapping("/tree")
    public R<List<SysRole>> tree() {
        return R.success(roleService.getRoleTree());
    }

    @PostMapping
    @CheckPermission("sys:role:add")
    @AuditLog(action = "新增角色", resourceType = "Role")
    public R<SysRole> create(@Valid @RequestBody SysRole role) {
        return R.success(roleService.createRole(role), "创建成功");
    }

    @PutMapping
    @CheckPermission("sys:role:edit")
    @AuditLog(action = "编辑角色", resourceType = "Role")
    public R<SysRole> update(@RequestBody SysRole role) {
        return R.success(roleService.updateRole(role), "更新成功");
    }

    @DeleteMapping("/{id}")
    @CheckPermission("sys:role:delete")
    @AuditLog(action = "删除角色", resourceType = "Role")
    public R<Void> delete(@PathVariable Long id) {
        roleService.deleteRole(id);
        return R.success(null, "删除成功");
    }

    // ====== 权限分配 ======

    @GetMapping("/{roleId}/permissions")
    public R<List<Long>> getRolePermissions(@PathVariable Long roleId) {
        return R.success(roleService.getRolePermissionIds(roleId));
    }

    @PutMapping("/permissions")
    @CheckPermission("sys:role:assign-perm")
    @AuditLog(action = "分配角色权限", resourceType = "Role")
    public R<Void> assignPermissions(@Valid @RequestBody RoleAssignDTO dto) {
        roleService.assignPermissions(dto);
        return R.success(null, "权限分配成功");
    }

    // ====== 角色互斥 ======

    @GetMapping("/{roleId}/exclusions")
    public R<List<Long>> getExclusions(@PathVariable Long roleId) {
        return R.success(roleService.getRoleExclusionIds(roleId));
    }

    @PostMapping("/exclusion")
    @CheckPermission("sys:role:edit")
    @AuditLog(action = "设置角色互斥", resourceType = "Role")
    public R<Void> setExclusion(@RequestParam Long roleIdA, @RequestParam Long roleIdB) {
        roleService.setRoleExclusion(roleIdA, roleIdB);
        return R.success(null, "互斥设置成功");
    }

    @DeleteMapping("/exclusion")
    @CheckPermission("sys:role:edit")
    @AuditLog(action = "取消角色互斥", resourceType = "Role")
    public R<Void> removeExclusion(@RequestParam Long roleIdA, @RequestParam Long roleIdB) {
        roleService.removeRoleExclusion(roleIdA, roleIdB);
        return R.success(null, "互斥取消成功");
    }
}
