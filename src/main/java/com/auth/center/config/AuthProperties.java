package com.auth.center.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "auth")
public class AuthProperties {

    private int loginMaxFail = 5;
    private int loginLockMinutes = 15;
    private boolean detectRemoteLogin = true;
    private List<String> auditPaths;
}
