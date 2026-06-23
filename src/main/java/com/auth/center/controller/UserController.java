package com.auth.center.controller;

import com.auth.center.annotation.AuditLog;
import com.auth.center.annotation.CheckPermission;
import com.auth.center.model.dto.UserRoleDTO;
import com.auth.center.model.entity.SysUser;
import com.auth.center.model.vo.R;
import com.auth.center.service.SysUserService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@CheckPermission("sys:user:list")
public class UserController {

    private final SysUserService userService;

    @GetMapping("/page")
    public R<IPage<SysUser>> page(@RequestParam(defaultValue = "1") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  @RequestParam(required = false) Map<String, Object> params) {
        Page<SysUser> pageInfo = new Page<>(page, size);
        return R.success(userService.pageUsers(pageInfo, params));
    }

    @GetMapping("/{id}")
    public R<SysUser> getById(@PathVariable Long id) {
        return R.success(userService.getById(id));
    }

    @PostMapping
    @CheckPermission("sys:user:add")
    @AuditLog(action = "新增用户", resourceType = "User")
    public R<SysUser> create(@Valid @RequestBody SysUser user) {
        return R.success(userService.createUser(user), "创建成功");
    }

    @PutMapping
    @CheckPermission("sys:user:edit")
    @AuditLog(action = "编辑用户", resourceType = "User")
    public R<SysUser> update(@RequestBody SysUser user) {
        return R.success(userService.updateUser(user), "更新成功");
    }

    @PutMapping("/status")
    @CheckPermission("sys:user:edit")
    @AuditLog(action = "修改用户状态", resourceType = "User")
    public R<Void> updateStatus(@RequestParam Long userId, @RequestParam Integer status) {
        userService.updateUserStatus(userId, status);
        return R.success(null, status == 1 ? "启用成功" : "禁用成功");
    }

    @PutMapping("/reset-password")
    @CheckPermission("sys:user:reset-pwd")
    @AuditLog(action = "重置用户密码", resourceType = "User")
    public R<Void> resetPassword(@RequestParam Long userId, @RequestParam String newPassword) {
        userService.resetPassword(userId, newPassword);
        return R.success(null, "密码重置成功");
    }

    @DeleteMapping("/{id}")
    @CheckPermission("sys:user:delete")
    @AuditLog(action = "删除用户", resourceType = "User")
    public R<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return R.success(null, "删除成功");
    }

    // ====== 角色分配 ======

    @GetMapping("/{userId}/roles")
    public R<List<Long>> getUserRoles(@PathVariable Long userId) {
        return R.success(userService.getUserRoleIds(userId));
    }

    @PutMapping("/roles")
    @CheckPermission("sys:user:edit")
    @AuditLog(action = "分配用户角色", resourceType = "User")
    public R<Void> assignRoles(@Valid @RequestBody UserRoleDTO dto) {
        userService.assignRoles(dto);
        return R.success(null, "角色分配成功");
    }
}
