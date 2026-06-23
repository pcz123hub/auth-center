package com.auth.center.service;

import com.auth.center.model.dto.LoginDTO;
import com.auth.center.model.dto.PasswordChangeDTO;
import com.auth.center.model.dto.UserRoleDTO;
import com.auth.center.model.entity.SysUser;
import com.auth.center.model.vo.RouterVO;
import com.auth.center.model.vo.UserVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;
import java.util.Map;

public interface SysUserService {

    /**
     * 用户登录
     */
    Map<String, Object> login(LoginDTO dto, String ip, String userAgent);

    /**
     * 用户退出
     */
    void logout(String clientType);

    /**
     * 刷新令牌
     */
    Map<String, Object> refreshToken(String refreshToken, String clientType);

    /**
     * 获取当前用户信息
     */
    UserVO getCurrentUser();

    /**
     * 获取当前用户路由（菜单树）
     */
    List<RouterVO> getCurrentUserRoutes();

    /**
     * 获取当前用户权限标识列表
     */
    List<String> getCurrentUserPerms();

    /**
     * 分页查询用户
     */
    IPage<SysUser> pageUsers(Page<SysUser> page, Map<String, Object> params);

    /**
     * 根据ID获取用户
     */
    SysUser getById(Long id);

    /**
     * 创建用户
     */
    SysUser createUser(SysUser user);

    /**
     * 更新用户
     */
    SysUser updateUser(SysUser user);

    /**
     * 更新用户状态
     */
    void updateUserStatus(Long userId, Integer status);

    /**
     * 重置密码
     */
    void resetPassword(Long userId, String newPassword);

    /**
     * 修改密码
     */
    void changePassword(PasswordChangeDTO dto);

    /**
     * 分配用户角色
     */
    void assignRoles(UserRoleDTO dto);

    /**
     * 获取用户角色ID列表
     */
    List<Long> getUserRoleIds(Long userId);

    /**
     * 删除用户
     */
    void deleteUser(Long userId);
}
