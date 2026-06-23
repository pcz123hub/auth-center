package com.auth.center.controller;

import com.auth.center.annotation.AuditLog;
import com.auth.center.annotation.CheckPermission;
import com.auth.center.enums.ResultCode;
import com.auth.center.model.entity.SysOauth2Client;
import com.auth.center.model.vo.R;
import com.auth.center.service.OAuth2Service;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/oauth2")
@RequiredArgsConstructor
public class OAuth2Controller {

    private final OAuth2Service oauth2Service;

    // ========== 授权码模式 ==========

    @GetMapping("/authorize")
    public void authorize(@RequestParam String clientId,
                          @RequestParam String redirectUri,
                          @RequestParam(defaultValue = "code") String responseType,
                          @RequestParam(required = false) String scope,
                          @RequestParam(required = false) String state,
                          HttpServletResponse response) {
        oauth2Service.authorize(clientId, redirectUri, responseType, scope, state, response);
    }

    @PostMapping("/token")
    public R<Object> getToken(@RequestParam String clientId,
                              @RequestParam(required = false) String clientSecret,
                              @RequestParam(required = false) String code,
                              @RequestParam(required = false) String redirectUri,
                              @RequestParam(defaultValue = "authorization_code") String grantType,
                              @RequestParam(required = false) String username,
                              @RequestParam(required = false) String password,
                              @RequestParam(required = false) String scope,
                              @RequestParam(required = false) String refreshToken) {
        return switch (grantType) {
            case "authorization_code" ->
                    oauth2Service.getTokenByCode(clientId, clientSecret, code, redirectUri, grantType);
            case "password" ->
                    oauth2Service.getTokenByPassword(clientId, clientSecret, username, password, scope);
            case "client_credentials" ->
                    oauth2Service.getTokenByClientCredentials(clientId, clientSecret, scope);
            case "refresh_token" ->
                    oauth2Service.refreshOAuth2Token(clientId, clientSecret, refreshToken);
            default ->
                    R.failed(ResultCode.FAILED, "不支持的 grant_type: " + grantType);
        };
    }

    // ========== 管理端 ==========

    @GetMapping("/client/list")
    @CheckPermission("sys:oauth2:list")
    public R<List<SysOauth2Client>> listClients() {
        return R.success(oauth2Service.listClients());
    }

    @PostMapping("/client")
    @CheckPermission("sys:oauth2:add")
    @AuditLog(action = "新增OAuth2客户端", resourceType = "OAuth2Client")
    public R<SysOauth2Client> createClient(@Valid @RequestBody SysOauth2Client client) {
        return R.success(oauth2Service.createClient(client), "创建成功");
    }

    @PutMapping("/client")
    @CheckPermission("sys:oauth2:edit")
    @AuditLog(action = "编辑OAuth2客户端", resourceType = "OAuth2Client")
    public R<SysOauth2Client> updateClient(@RequestBody SysOauth2Client client) {
        return R.success(oauth2Service.updateClient(client), "更新成功");
    }

    @DeleteMapping("/client/{id}")
    @CheckPermission("sys:oauth2:delete")
    @AuditLog(action = "删除OAuth2客户端", resourceType = "OAuth2Client")
    public R<Void> deleteClient(@PathVariable Long id) {
        oauth2Service.deleteClient(id);
        return R.success(null, "删除成功");
    }
}
