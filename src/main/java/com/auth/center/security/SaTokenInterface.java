package com.auth.center.security;

import cn.dev33.satoken.stp.StpInterface;
import com.auth.center.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SaTokenInterface implements StpInterface {

    private final SysUserMapper userMapper;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        long userId = Long.parseLong(loginId.toString());
        return getAllPerms(userId);
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        long userId = Long.parseLong(loginId.toString());
        return userMapper.selectRoleCodesByUserId(userId);
    }

    private List<String> getAllPerms(Long userId) {
        List<String> perms = new ArrayList<>();
        perms.addAll(userMapper.selectPermCodesByUserId(userId));
        List<String> permsList = userMapper.selectPermsByUserId(userId);
        for (String p : permsList) {
            if (p != null) {
                for (String s : p.split(",")) {
                    String trimmed = s.trim();
                    if (!trimmed.isEmpty() && !perms.contains(trimmed)) {
                        perms.add(trimmed);
                    }
                }
            }
        }
        return perms;
    }
}
