package com.auth.center.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.auth.center.annotation.RateLimit;
import com.auth.center.model.dto.LoginDTO;
import com.auth.center.model.dto.PasswordChangeDTO;
import com.auth.center.model.dto.RefreshTokenDTO;
import com.auth.center.model.vo.R;
import com.auth.center.model.vo.RouterVO;
import com.auth.center.model.vo.UserVO;
import com.auth.center.service.SysUserService;
import com.auth.center.utils.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SysUserService userService;

    @PostMapping("/login")
    @RateLimit(time = 60, count = 10)
    public R<Map<String, Object>> login(@Valid @RequestBody LoginDTO dto, HttpServletRequest request) {
        String ip = SecurityUtils.getClientIp(request);
        String userAgent = SecurityUtils.getUserAgent(request);
        Map<String, Object> result = userService.login(dto, ip, userAgent);
        return R.success(result, "登录成功");
    }

    @PostMapping("/logout")
    public R<Void> logout(@RequestParam(defaultValue = "WEB") String clientType) {
        userService.logout(clientType);
        return R.success(null, "退出成功");
    }

    @PostMapping("/refresh")
    public R<Map<String, Object>> refresh(@Valid @RequestBody RefreshTokenDTO dto) {
        Map<String, Object> result = userService.refreshToken(dto.getRefreshToken(), dto.getClientType());
        return R.success(result);
    }

    @GetMapping("/me")
    public R<UserVO> getCurrentUser() {
        return R.success(userService.getCurrentUser());
    }

    @GetMapping("/menus")
    public R<List<RouterVO>> getMenus() {
        return R.success(userService.getCurrentUserRoutes());
    }

    @GetMapping("/permissions")
    public R<List<String>> getPermissions() {
        return R.success(userService.getCurrentUserPerms());
    }

    @PostMapping("/change-password")
    public R<Void> changePassword(@Valid @RequestBody PasswordChangeDTO dto) {
        userService.changePassword(dto);
        return R.success(null, "密码修改成功，请重新登录");
    }

    @GetMapping("/check")
    public R<Boolean> checkLogin() {
        return R.success(StpUtil.isLogin());
    }
}
