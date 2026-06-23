package com.auth.center.utils;

import cn.hutool.crypto.digest.BCrypt;
import cn.hutool.crypto.digest.DigestUtil;
import lombok.experimental.UtilityClass;

import java.util.UUID;

@UtilityClass
public class PasswordUtils {

    /**
     * BCrypt 加密密码
     */
    public static String encode(String rawPassword) {
        return BCrypt.hashpw(rawPassword);
    }

    /**
     * 校验密码
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        return BCrypt.checkpw(rawPassword, encodedPassword);
    }

    /**
     * 生成随机盐值
     */
    public static String generateSalt() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    /**
     * 生成OAuth2授权码
     */
    public static String generateCode() {
        return DigestUtil.md5Hex(UUID.randomUUID().toString()).substring(0, 32);
    }
}
