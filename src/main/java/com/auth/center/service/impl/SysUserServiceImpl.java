package com.auth.center.service.impl;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.SaLoginModel;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.auth.center.config.AuthProperties;
import com.auth.center.enums.ResultCode;
import com.auth.center.exception.BusinessException;
import com.auth.center.mapper.*;
import com.auth.center.model.dto.LoginDTO;
import com.auth.center.model.dto.PasswordChangeDTO;
import com.auth.center.model.dto.UserRoleDTO;
import com.auth.center.model.entity.*;
import com.auth.center.model.vo.RouterVO;
import com.auth.center.model.vo.UserVO;
import com.auth.center.service.SysAuditLogService;
import com.auth.center.service.SysUserService;
import com.auth.center.utils.PasswordUtils;
import com.auth.center.utils.SecurityUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleExclusionMapper roleExclusionMapper;
    private final SysLoginRecordMapper loginRecordMapper;
    private final SysAuditLogService auditLogService;
    private final AuthProperties authProperties;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> login(LoginDTO dto, String ip, String userAgent) {
        String username = dto.getUsername().trim();
        String clientType = dto.getClientType();

        // 1. 查找用户
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, username)
                        .eq(SysUser::getDeleted, 0));
        if (user == null) {
            auditLogService.recordLogin(null, username, "LOGIN", clientType, ip, userAgent, false, "用户不存在");
            throw new BusinessException(ResultCode.USER_LOGIN_FAILED);
        }

        // 2. 检查账号是否锁定
        if (user.getLockUntil() != null && user.getLockUntil().isAfter(LocalDateTime.now())) {
            auditLogService.recordLogin(user.getId(), username, "LOGIN", clientType, ip, userAgent, false, "账号被锁定");
            throw new BusinessException(ResultCode.USER_LOCKED);
        }

        // 3. 检查账号状态
        if (user.getStatus() == 0) {
            auditLogService.recordLogin(user.getId(), username, "LOGIN", clientType, ip, userAgent, false, "账号被禁用");
            throw new BusinessException(ResultCode.USER_DISABLED);
        }

        // 4. 检查是否过期
        if (user.getExpireAt() != null && user.getExpireAt().isBefore(LocalDateTime.now())) {
            auditLogService.recordLogin(user.getId(), username, "LOGIN", clientType, ip, userAgent, false, "账号已过期");
            throw new BusinessException(ResultCode.USER_EXPIRED);
        }

        // 5. 校验密码
        if (!PasswordUtils.matches(dto.getPassword(), user.getPassword())) {
            // 登录失败计数
            int failCount = user.getLoginFailCount() == null ? 0 : user.getLoginFailCount();
            failCount++;
            user.setLoginFailCount(failCount);

            if (failCount >= authProperties.getLoginMaxFail()) {
                user.setLockUntil(LocalDateTime.now().plusMinutes(authProperties.getLoginLockMinutes()));
                user.setLoginFailCount(0);
                log.warn("用户[{}]登录失败{}次，锁定{}分钟", username, failCount, authProperties.getLoginLockMinutes());
            }
            userMapper.updateById(user);

            auditLogService.recordLogin(user.getId(), username, "LOGIN", clientType, ip, userAgent, false, "密码错误");
            throw new BusinessException(ResultCode.USER_LOGIN_FAILED);
        }

        // 6. 异地登录检测
        if (authProperties.isDetectRemoteLogin()) {
            String lastIp = user.getLastLoginIp();
            if (StrUtil.isNotBlank(lastIp) && !lastIp.equals(ip)) {
                log.info("检测到异地登录: 用户[{}], 上次IP[{}], 本次IP[{}]", username, lastIp, ip);
            }
        }

        // 7. 登录成功，重置失败计数
        user.setLoginFailCount(0);
        user.setLockUntil(null);
        user.setLastLoginIp(ip);
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);

        // 8. Sa-Token 登录（按客户端类型独立管理会话）
        StpUtil.login(user.getId(), new SaLoginModel()
                .setExtra("username", user.getUsername())
                .setExtra("realName", user.getRealName())
                .setExtra("clientType", clientType)
                .setExtra("loginIp", ip));

        // 9. 获取用户权限，缓存到 Session
        List<String> roleCodes = userMapper.selectRoleCodesByUserId(user.getId());
        List<String> permCodes = userMapper.selectPermCodesByUserId(user.getId());
        // 合并 perms 列中的权限标识
        List<String> permsList = userMapper.selectPermsByUserId(user.getId());
        for (String p : permsList) {
            if (p != null) {
                for (String s : p.split(",")) {
                    String trimmed = s.trim();
                    if (!trimmed.isEmpty() && !permCodes.contains(trimmed)) {
                        permCodes.add(trimmed);
                    }
                }
            }
        }

        SaSession session = StpUtil.getTokenSession();
        session.set("roleCodes", roleCodes);
        session.set("permCodes", permCodes);

        // 10. 记录登录日志
        auditLogService.recordLogin(user.getId(), username, "LOGIN", clientType, ip, userAgent, true, null);

        // 11. 构建返回
        Map<String, Object> result = new HashMap<>();
        result.put("token", StpUtil.getTokenValue());
        result.put("tokenInfo", StpUtil.getTokenInfo());
        result.put("userInfo", buildUserVO(user, roleCodes, permCodes));
        return result;
    }

    @Override
    public void logout(String clientType) {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId != null) {
            String username = SecurityUtils.getCurrentUsername();
            String ip = SecurityUtils.getClientIp(null);
            auditLogService.recordLogin(userId, username, "LOGOUT", clientType, ip, null, true, null);
        }
        StpUtil.logout();
    }

    @Override
    public Map<String, Object> refreshToken(String refreshToken, String clientType) {
        // Sa-Token JWT 模式无需手动 refresh，直接获取新 Token
        if (StpUtil.isLogin()) {
            Map<String, Object> result = new HashMap<>();
            result.put("token", StpUtil.getTokenValue());
            result.put("tokenInfo", StpUtil.getTokenInfo());
            return result;
        }
        throw new BusinessException(ResultCode.TOKEN_INVALID);
    }

    @Override
    public UserVO getCurrentUser() {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        List<String> roleCodes = userMapper.selectRoleCodesByUserId(userId);
        List<String> permCodes = getFullPerms(userId);

        return buildUserVO(user, roleCodes, permCodes);
    }

    @Override
    public List<RouterVO> getCurrentUserRoutes() {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) return Collections.emptyList();

        // 超级管理员（ID=1）拥有所有菜单
        List<SysPermission> menus;
        if (userId == 1L) {
            menus = permissionMapper.selectList(new LambdaQueryWrapper<SysPermission>()
                    .in(SysPermission::getPermType, 1, 2)
                    .eq(SysPermission::getStatus, 1)
                    .eq(SysPermission::getDeleted, 0)
                    .orderByAsc(SysPermission::getSort));
        } else {
            menus = permissionMapper.selectMenuByUserId(userId);
        }

        // 构建路由树
        List<RouterVO> routerList = menus.stream().map(this::convertToRouter).collect(Collectors.toList());
        return buildRouterTree(routerList);
    }

    @Override
    public List<String> getCurrentUserPerms() {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) return Collections.emptyList();

        if (userId == 1L) {
            // admin 拥有所有权限
            List<SysPermission> all = permissionMapper.selectList(
                    new LambdaQueryWrapper<SysPermission>()
                            .eq(SysPermission::getStatus, 1)
                            .eq(SysPermission::getDeleted, 0)
                            .and(w -> w.isNotNull(SysPermission::getPermCode).ne(SysPermission::getPermCode, "")
                                    .or().isNotNull(SysPermission::getPerms).ne(SysPermission::getPerms, "")));
            List<String> result = new ArrayList<>();
            for (SysPermission p : all) {
                if (StrUtil.isNotBlank(p.getPermCode())) result.add(p.getPermCode());
                if (StrUtil.isNotBlank(p.getPerms())) {
                    for (String s : p.getPerms().split(",")) {
                        String trimmed = s.trim();
                        if (!trimmed.isEmpty() && !result.contains(trimmed)) result.add(trimmed);
                    }
                }
            }
            return result;
        }
        return getFullPerms(userId);
    }

    @Override
    public IPage<SysUser> pageUsers(Page<SysUser> page, Map<String, Object> params) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getDeleted, 0);

        if (params != null) {
            String username = (String) params.get("username");
            if (StrUtil.isNotBlank(username)) {
                wrapper.like(SysUser::getUsername, username);
            }
            String realName = (String) params.get("realName");
            if (StrUtil.isNotBlank(realName)) {
                wrapper.like(SysUser::getRealName, realName);
            }
            String phone = (String) params.get("phone");
            if (StrUtil.isNotBlank(phone)) {
                wrapper.like(SysUser::getPhone, phone);
            }
            Integer status = null;
            Object statusObj = params.get("status");
            if (statusObj instanceof Integer) {
                status = (Integer) statusObj;
            } else if (statusObj instanceof String && StrUtil.isNotBlank((String) statusObj)) {
                status = Integer.parseInt((String) statusObj);
            }
            if (status != null) {
                wrapper.eq(SysUser::getStatus, status);
            }
        }
        wrapper.orderByDesc(SysUser::getCreateTime);
        return userMapper.selectPage(page, wrapper);
    }

    @Override
    public SysUser getById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public SysUser createUser(SysUser user) {
        // 检查用户名唯一
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, user.getUsername())
                        .eq(SysUser::getDeleted, 0));
        if (count > 0) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
        }
        user.setPassword(PasswordUtils.encode(user.getPassword()));
        user.setCreateBy(SecurityUtils.getCurrentUsername());
        userMapper.insert(user);
        return user;
    }

    @Override
    public SysUser updateUser(SysUser user) {
        SysUser existing = userMapper.selectById(user.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        user.setUpdateBy(SecurityUtils.getCurrentUsername());
        userMapper.updateById(user);
        return userMapper.selectById(user.getId());
    }

    @Override
    public void updateUserStatus(Long userId, Integer status) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        user.setStatus(status);
        user.setUpdateBy(SecurityUtils.getCurrentUsername());
        userMapper.updateById(user);

        // 如果禁用账号，强制下线
        if (status == 0) {
            StpUtil.kickout(userId);
        }
    }

    @Override
    public void resetPassword(Long userId, String newPassword) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        user.setPassword(PasswordUtils.encode(newPassword));
        user.setUpdateBy(SecurityUtils.getCurrentUsername());
        userMapper.updateById(user);

        // 重置密码后强制下线，让用户重新登录
        StpUtil.kickout(userId);
    }

    @Override
    public void changePassword(PasswordChangeDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        SysUser user = userMapper.selectById(userId);
        if (!PasswordUtils.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException(1008, "旧密码不正确");
        }
        user.setPassword(PasswordUtils.encode(dto.getNewPassword()));
        user.setUpdateBy(user.getUsername());
        userMapper.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(UserRoleDTO dto) {
        Long userId = dto.getUserId();
        List<Long> newRoleIds = dto.getRoleIds();

        // 1. 检查角色互斥
        if (CollUtil.isNotEmpty(newRoleIds) && newRoleIds.size() > 1) {
            List<SysRoleExclusion> exclusions = roleExclusionMapper.selectList(null);
            for (SysRoleExclusion ex : exclusions) {
                if (newRoleIds.contains(ex.getRoleIdA()) && newRoleIds.contains(ex.getRoleIdB())) {
                    SysRole roleA = roleMapper.selectById(ex.getRoleIdA());
                    SysRole roleB = roleMapper.selectById(ex.getRoleIdB());
                    throw new BusinessException(ResultCode.FAILED.getCode(),
                            String.format("角色「%s」与「%s」互斥，不能同时分配", roleA.getRoleName(), roleB.getRoleName()));
                }
            }
        }

        // 2. 删除旧关联
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));

        // 3. 插入新关联
        if (CollUtil.isNotEmpty(newRoleIds)) {
            List<SysUserRole> list = newRoleIds.stream()
                    .map(roleId -> {
                        SysUserRole ur = new SysUserRole();
                        ur.setUserId(userId);
                        ur.setRoleId(roleId);
                        return ur;
                    }).collect(Collectors.toList());
            list.forEach(userRoleMapper::insert);
        }

        // 4. 清除该用户的权限缓存
        StpUtil.kickout(userId);
        log.info("用户[{}]角色变更，已强制下线", userId);
    }

    @Override
    public List<Long> getUserRoleIds(Long userId) {
        List<SysUserRole> list = userRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));
        return list.stream().map(SysUserRole::getRoleId).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long userId) {
        if (userId == 1L) {
            throw new BusinessException(ResultCode.FAILED.getCode(), "不能删除超级管理员");
        }
        // 强制下线
        StpUtil.kickout(userId);
        userMapper.deleteById(userId);
    }

    // ========== 私有方法 ==========

    /** 合并 perm_code 和 perms 列的所有权限标识 */
    private List<String> getFullPerms(Long userId) {
        List<String> permCodes = userMapper.selectPermCodesByUserId(userId);
        List<String> permsList = userMapper.selectPermsByUserId(userId);
        for (String p : permsList) {
            if (p != null) {
                for (String s : p.split(",")) {
                    String trimmed = s.trim();
                    if (!trimmed.isEmpty() && !permCodes.contains(trimmed)) {
                        permCodes.add(trimmed);
                    }
                }
            }
        }
        return permCodes;
    }

    private UserVO buildUserVO(SysUser user, List<String> roleCodes, List<String> permCodes) {
        UserVO vo = new UserVO();
        BeanUtil.copyProperties(user, vo);
        vo.setRoles(roleCodes);
        vo.setPermissions(permCodes);
        return vo;
    }

    private RouterVO convertToRouter(SysPermission p) {
        RouterVO router = new RouterVO();
        router.setId(p.getId());
        router.setParentId(p.getParentId());
        router.setName(String.valueOf(p.getId()));
        router.setPath(p.getPath() != null ? p.getPath() : "");
        router.setComponent(p.getComponent());
        router.setIcon(p.getIcon());
        router.setSort(p.getSort());
        router.setVisible(p.getVisible());
        router.setPermCode(p.getPermCode());

        RouterVO.Meta meta;
        List<String> perms = p.getPerms() != null ?
                Arrays.asList(p.getPerms().split(",")) : Collections.emptyList();
        meta = new RouterVO.Meta(p.getPermName(), p.getIcon(), perms, p.getVisible() == 0);
        router.setMeta(meta);
        return router;
    }

    private List<RouterVO> buildRouterTree(List<RouterVO> flatList) {
        Map<Long, List<RouterVO>> childrenMap = flatList.stream()
                .filter(r -> r.getParentId() != null && r.getParentId() != 0)
                .collect(Collectors.groupingBy(RouterVO::getParentId));

        List<RouterVO> roots = flatList.stream()
                .filter(r -> r.getParentId() == null || r.getParentId() == 0)
                .sorted(Comparator.comparingInt(RouterVO::getSort))
                .collect(Collectors.toList());

        roots.forEach(r -> setChildren(r, childrenMap));
        return roots;
    }

    private void setChildren(RouterVO parent, Map<Long, List<RouterVO>> childrenMap) {
        List<RouterVO> children = childrenMap.getOrDefault(parent.getId(), Collections.emptyList());
        children.sort(Comparator.comparingInt(RouterVO::getSort));
        parent.setChildren(children);
        children.forEach(c -> setChildren(c, childrenMap));
    }
}
