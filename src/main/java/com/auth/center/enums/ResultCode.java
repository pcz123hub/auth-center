package com.auth.center.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAILED(400, "操作失败"),
    UNAUTHORIZED(401, "未登录或令牌已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    TOO_MANY_REQUESTS(429, "请求过于频繁"),

    PARAM_ERROR(1001, "参数错误"),
    PARAM_MISSING(1002, "缺少必要参数"),
    PARAM_INVALID(1003, "参数校验失败"),

    USER_NOT_FOUND(2001, "用户不存在"),
    USER_PASSWORD_ERROR(2002, "密码错误"),
    USER_LOCKED(2003, "账号已被锁定，请稍后再试"),
    USER_DISABLED(2004, "账号已被禁用"),
    USER_EXPIRED(2005, "账号已过期"),
    USER_ALREADY_EXISTS(2006, "账号已存在"),
    USER_LOGIN_FAILED(2007, "用户名或密码错误"),
    USER_REMOTE_LOGIN(2008, "检测到异地登录，已强制下线"),
    USER_LOGIN_EXPIRED(2009, "登录已过期，请重新登录"),

    TOKEN_INVALID(3001, "令牌无效"),
    TOKEN_EXPIRED(3002, "令牌已过期"),
    TOKEN_MISSING(3003, "缺少令牌"),

    PERMISSION_DENIED(4001, "权限不足"),
    ROLE_NOT_FOUND(4002, "角色不存在"),
    ROLE_ALREADY_EXISTS(4003, "角色已存在"),
    ROLE_IN_USE(4004, "角色已被用户使用，无法删除"),
    PERMISSION_NOT_FOUND(4005, "权限标识不存在"),

    SYSTEM_ERROR(5000, "系统内部错误"),
    DB_ERROR(5001, "数据库错误"),
    REDIS_ERROR(5002, "缓存服务异常"),
    RATE_LIMIT(5003, "操作频率过高"),

    OAUTH2_INVALID_GRANT(6001, "授权码无效或已过期"),
    OAUTH2_INVALID_CLIENT(6002, "客户端信息无效"),
    OAUTH2_INVALID_SCOPE(6003, "授权范围无效"),
    OAUTH2_INVALID_REDIRECT(6004, "回调地址不匹配"),

    AUDIT_LOG_ERROR(7001, "审计日志记录失败"),
    ;

    private final int code;
    private final String message;
}
