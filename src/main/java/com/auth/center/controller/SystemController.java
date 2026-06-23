package com.auth.center.controller;

import com.auth.center.mapper.SysPermissionMapper;
import com.auth.center.mapper.SysRoleMapper;
import com.auth.center.mapper.SysUserMapper;
import com.auth.center.model.entity.SysPermission;
import com.auth.center.model.entity.SysRole;
import com.auth.center.model.entity.SysUser;
import com.auth.center.model.vo.R;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/system")
@RequiredArgsConstructor
public class SystemController {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;

    @GetMapping("/stats")
    public R<Map<String, Object>> stats() {
        Map<String, Object> data = new HashMap<>();
        data.put("userCount", userMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getDeleted, 0)));
        data.put("roleCount", roleMapper.selectCount(
                new LambdaQueryWrapper<SysRole>().eq(SysRole::getDeleted, 0)));
        data.put("permCount", permissionMapper.selectCount(
                new LambdaQueryWrapper<SysPermission>().eq(SysPermission::getDeleted, 0)));
        data.put("onlineCount", "-");
        return R.success(data);
    }
}
