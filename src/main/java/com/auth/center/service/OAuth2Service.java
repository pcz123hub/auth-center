package com.auth.center.service;

import com.auth.center.model.entity.SysOauth2Client;
import com.auth.center.model.vo.R;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

public interface OAuth2Service {

    /**
     * 获取授权码
     */
    void authorize(String clientId, String redirectUri, String responseType,
                   String scope, String state, HttpServletResponse response);

    /**
     * 通过授权码获取令牌
     */
    R<Object> getTokenByCode(String clientId, String clientSecret, String code,
                             String redirectUri, String grantType);

    /**
     * 密码模式获取令牌
     */
    R<Object> getTokenByPassword(String clientId, String clientSecret,
                                 String username, String password, String scope);

    /**
     * 客户端凭证模式
     */
    R<Object> getTokenByClientCredentials(String clientId, String clientSecret, String scope);

    /**
     * 刷新令牌
     */
    R<Object> refreshOAuth2Token(String clientId, String clientSecret, String refreshToken);

    /**
     * 查询所有客户端
     */
    List<SysOauth2Client> listClients();

    /**
     * 创建客户端
     */
    SysOauth2Client createClient(SysOauth2Client client);

    /**
     * 更新客户端
     */
    SysOauth2Client updateClient(SysOauth2Client client);

    /**
     * 删除客户端
     */
    void deleteClient(Long id);
}
