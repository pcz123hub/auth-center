package com.auth.center.controller;

import com.auth.center.annotation.AuditLog;
import com.auth.center.annotation.CheckPermission;
import com.auth.center.model.entity.SysPermission;
import com.auth.center.model.vo.PermissionVO;
import com.auth.center.model.vo.R;
import com.auth.center.service.SysPermissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/permission")
@RequiredArgsConstructor
@CheckPermission("sys:perm:list")
public class PermissionController {

    private final SysPermissionService permissionService;

    @GetMapping("/tree")
    public R<List<PermissionVO>> tree() {
        return R.success(permissionService.getPermissionTree());
    }

    @GetMapping("/{id}")
    public R<SysPermission> getById(@PathVariable Long id) {
        return R.success(permissionService.getById(id));
    }

    @PostMapping
    @CheckPermission("sys:perm:add")
    @AuditLog(action = "新增菜单/权限", resourceType = "Permission")
    public R<SysPermission> create(@Valid @RequestBody SysPermission permission) {
        return R.success(permissionService.createPermission(permission), "创建成功");
    }

    @PutMapping
    @CheckPermission("sys:perm:edit")
    @AuditLog(action = "编辑菜单/权限", resourceType = "Permission")
    public R<SysPermission> update(@RequestBody SysPermission permission) {
        return R.success(permissionService.updatePermission(permission), "更新成功");
    }

    @DeleteMapping("/{id}")
    @CheckPermission("sys:perm:delete")
    @AuditLog(action = "删除菜单/权限", resourceType = "Permission")
    public R<Void> delete(@PathVariable Long id) {
        permissionService.deletePermission(id);
        return R.success(null, "删除成功");
    }
}
