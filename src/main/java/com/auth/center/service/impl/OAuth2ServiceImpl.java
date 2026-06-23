package com.auth.center.service.impl;

import cn.dev33.satoken.stp.SaLoginModel;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.auth.center.enums.ResultCode;
import com.auth.center.exception.BusinessException;
import com.auth.center.mapper.SysOauth2ClientMapper;
import com.auth.center.mapper.SysUserMapper;
import com.auth.center.model.entity.SysOauth2Client;
import com.auth.center.model.entity.SysUser;
import com.auth.center.model.vo.R;
import com.auth.center.service.OAuth2Service;
import com.auth.center.utils.PasswordUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class OAuth2ServiceImpl implements OAuth2Service {

    // 模拟授权码存储（生产环境应用 Redis）
    private static final Map<String, OAuth2Code> CODE_STORE = new ConcurrentHashMap<>();
    // 模拟 refresh_token 存储
    private static final Map<String, OAuth2RefreshToken> REFRESH_TOKEN_STORE = new ConcurrentHashMap<>();

    private final SysOauth2ClientMapper oauth2ClientMapper;
    private final SysUserMapper userMapper;

    @Override
    public void authorize(String clientId, String redirectUri, String responseType,
                          String scope, String state, HttpServletResponse response) {
        // 1. 校验客户端信息
        SysOauth2Client client = validateClient(clientId, null);
        if (client == null) {
            writeError(response, "invalid_client", "客户端不存在或已禁用");
            return;
        }

        // 2. 校验回调地址
        if (StrUtil.isNotBlank(client.getRedirectUris()) && StrUtil.isNotBlank(redirectUri)) {
            boolean match = Arrays.stream(client.getRedirectUris().split(","))
                    .anyMatch(uri -> uri.trim().equals(redirectUri));
            if (!match && client.getAutoApprove() != 1) {
                writeError(response, "invalid_redirect_uri", "回调地址不匹配");
                return;
            }
        }

        // 3. 检查是否已登录
        if (!StpUtil.isLogin()) {
            // 重定向到登录页面
            try {
                response.sendRedirect("/api/oauth2/login?clientId=" + clientId
                        + "&redirectUri=" + redirectUri + "&state=" + state);
            } catch (IOException e) {
                log.error("重定向失败", e);
            }
            return;
        }

        // 4. 生成授权码（30秒有效）
        String code = PasswordUtils.generateCode();
        CODE_STORE.put(code, new OAuth2Code(
                clientId, StpUtil.getLoginIdAsString(), redirectUri,
                scope, System.currentTimeMillis() + 30000L));

        // 5. 回调
        String redirectUrl = redirectUri + "?code=" + code
                + (StrUtil.isNotBlank(state) ? "&state=" + state : "");
        try {
            response.sendRedirect(redirectUrl);
        } catch (IOException e) {
            log.error("重定向失败", e);
        }
    }

    @Override
    public R<Object> getTokenByCode(String clientId, String clientSecret, String code,
                                    String redirectUri, String grantType) {
        // 校验客户端
        SysOauth2Client client = validateClient(clientId, clientSecret);
        if (client == null) {
            return R.failed(ResultCode.OAUTH2_INVALID_CLIENT);
        }

        // 校验授权码
        OAuth2Code oAuth2Code = CODE_STORE.get(code);
        if (oAuth2Code == null || oAuth2Code.expireAt < System.currentTimeMillis()) {
            CODE_STORE.remove(code);
            return R.failed(ResultCode.OAUTH2_INVALID_GRANT);
        }
        CODE_STORE.remove(code); // 一次性使用

        if (!oAuth2Code.clientId.equals(clientId)) {
            return R.failed(ResultCode.OAUTH2_INVALID_GRANT);
        }

        // 登录用户
        String username = oAuth2Code.username;
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, username)
                        .eq(SysUser::getDeleted, 0));
        if (user == null) {
            return R.failed(ResultCode.USER_NOT_FOUND);
        }

        StpUtil.login(user.getId(), new SaLoginModel()
                .setExtra("username", user.getUsername())
                .setExtra("clientType", "OAUTH2")
                .setExtra("clientId", clientId));

        // 生成 access_token（使用 Sa-Token 的 token）
        String accessToken = StpUtil.getTokenValue();
        String refreshToken = PasswordUtils.generateCode();

        REFRESH_TOKEN_STORE.put(refreshToken, new OAuth2RefreshToken(
                user.getId().toString(), clientId,
                System.currentTimeMillis() + (client.getRefreshTokenValidity() * 1000L)));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("access_token", accessToken);
        result.put("token_type", "Bearer");
        result.put("expires_in", client.getAccessTokenValidity());
        result.put("refresh_token", refreshToken);
        result.put("scope", oAuth2Code.scope);

        log.info("OAuth2 授权码模式颁发令牌: clientId={}, username={}", clientId, username);
        return R.success(result);
    }

    @Override
    public R<Object> getTokenByPassword(String clientId, String clientSecret,
                                        String username, String password, String scope) {
        // 校验客户端
        SysOauth2Client client = validateClient(clientId, clientSecret);
        if (client == null) {
            return R.failed(ResultCode.OAUTH2_INVALID_CLIENT);
        }
        if (!client.getGrantTypes().contains("password")) {
            return R.failed(ResultCode.OAUTH2_INVALID_GRANT, "不支持密码模式");
        }

        // 用户名密码登录
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, username)
                        .eq(SysUser::getDeleted, 0));
        if (user == null || !PasswordUtils.matches(password, user.getPassword())) {
            return R.failed(ResultCode.USER_LOGIN_FAILED);
        }
        if (user.getStatus() == 0) {
            return R.failed(ResultCode.USER_DISABLED);
        }

        StpUtil.login(user.getId(), new SaLoginModel()
                .setExtra("username", user.getUsername())
                .setExtra("clientType", "OAUTH2")
                .setExtra("clientId", clientId));

        String accessToken = StpUtil.getTokenValue();
        String refreshToken = PasswordUtils.generateCode();

        REFRESH_TOKEN_STORE.put(refreshToken, new OAuth2RefreshToken(
                user.getId().toString(), clientId,
                System.currentTimeMillis() + (client.getRefreshTokenValidity() * 1000L)));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("access_token", accessToken);
        result.put("token_type", "Bearer");
        result.put("expires_in", client.getAccessTokenValidity());
        result.put("refresh_token", refreshToken);
        result.put("scope", scope);

        log.info("OAuth2 密码模式颁发令牌: clientId={}, username={}", clientId, username);
        return R.success(result);
    }

    @Override
    public R<Object> getTokenByClientCredentials(String clientId, String clientSecret, String scope) {
        SysOauth2Client client = validateClient(clientId, clientSecret);
        if (client == null) {
            return R.failed(ResultCode.OAUTH2_INVALID_CLIENT);
        }
        if (!client.getGrantTypes().contains("client_credentials")) {
            return R.failed(ResultCode.OAUTH2_INVALID_GRANT, "不支持客户端凭证模式");
        }

        // 客户端模式使用 clientId 作为登录ID
        StpUtil.login("client:" + clientId, new SaLoginModel()
                .setExtra("clientId", clientId)
                .setExtra("clientType", "OAUTH2_CLIENT"));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("access_token", StpUtil.getTokenValue());
        result.put("token_type", "Bearer");
        result.put("expires_in", client.getAccessTokenValidity());
        result.put("scope", scope);

        return R.success(result);
    }

    @Override
    public R<Object> refreshOAuth2Token(String clientId, String clientSecret, String refreshToken) {
        if (validateClient(clientId, clientSecret) == null) {
            return R.failed(ResultCode.OAUTH2_INVALID_CLIENT);
        }

        OAuth2RefreshToken stored = REFRESH_TOKEN_STORE.get(refreshToken);
        if (stored == null || stored.expireAt < System.currentTimeMillis()) {
            REFRESH_TOKEN_STORE.remove(refreshToken);
            return R.failed(ResultCode.TOKEN_EXPIRED);
        }

        // 重新登录
        StpUtil.login(stored.userId, new SaLoginModel()
                .setExtra("clientId", clientId)
                .setExtra("clientType", "OAUTH2"));

        REFRESH_TOKEN_STORE.remove(refreshToken);
        String newRefreshToken = PasswordUtils.generateCode();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("access_token", StpUtil.getTokenValue());
        result.put("token_type", "Bearer");
        result.put("refresh_token", newRefreshToken);

        return R.success(result);
    }

    @Override
    public List<SysOauth2Client> listClients() {
        return oauth2ClientMapper.selectList(
                new LambdaQueryWrapper<SysOauth2Client>()
                        .eq(SysOauth2Client::getDeleted, 0));
    }

    @Override
    public SysOauth2Client createClient(SysOauth2Client client) {
        client.setClientSecret(PasswordUtils.encode(client.getClientSecret()));
        oauth2ClientMapper.insert(client);
        return client;
    }

    @Override
    public SysOauth2Client updateClient(SysOauth2Client client) {
        oauth2ClientMapper.updateById(client);
        return oauth2ClientMapper.selectById(client.getId());
    }

    @Override
    public void deleteClient(Long id) {
        oauth2ClientMapper.deleteById(id);
    }

    // ========== 私有方法 ==========

    private SysOauth2Client validateClient(String clientId, String clientSecret) {
        SysOauth2Client client = oauth2ClientMapper.selectOne(
                new LambdaQueryWrapper<SysOauth2Client>()
                        .eq(SysOauth2Client::getClientId, clientId)
                        .eq(SysOauth2Client::getDeleted, 0));
        if (client == null || client.getStatus() == 0) {
            return null;
        }
        if (StrUtil.isNotBlank(clientSecret)) {
            if (!PasswordUtils.matches(clientSecret, client.getClientSecret())) {
                return null;
            }
        }
        return client;
    }

    private void writeError(HttpServletResponse response, String error, String description) {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(400);
        Map<String, String> errorBody = new LinkedHashMap<>();
        errorBody.put("error", error);
        errorBody.put("error_description", description);
        try {
            response.getWriter().write(JSONUtil.toJsonStr(errorBody));
        } catch (IOException e) {
            log.error("输出错误信息失败", e);
        }
    }

    // 内部类 - 授权码
    private record OAuth2Code(String clientId, String username, String redirectUri, String scope, long expireAt) {}

    // 内部类 - RefreshToken
    private record OAuth2RefreshToken(String userId, String clientId, long expireAt) {}
}
