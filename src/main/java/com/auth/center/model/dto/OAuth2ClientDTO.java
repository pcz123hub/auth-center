package com.auth.center.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OAuth2ClientDTO {
    @NotBlank(message = "客户端ID不能为空")
    private String clientId;

    @NotBlank(message = "客户端密钥不能为空")
    private String clientSecret;

    @NotBlank(message = "客户端名称不能为空")
    private String clientName;

    @NotBlank(message = "授权类型不能为空")
    private String grantTypes;

    private String redirectUris;
    private String scopes;
    private Integer autoApprove = 0;
    private Integer accessTokenValidity = 3600;
    private Integer refreshTokenValidity = 2592000;
    private Integer status = 1;
    private String remark;
}

@Data
class OAuth2ClientUpdateDTO {
    private Long id;
    private String clientName;
    private String redirectUris;
    private String scopes;
    private Integer autoApprove;
    private Integer accessTokenValidity;
    private Integer refreshTokenValidity;
    private Integer status;
    private String remark;
}
