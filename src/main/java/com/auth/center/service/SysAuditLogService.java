package com.auth.center.service;

import com.auth.center.model.entity.SysAuditLog;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.Map;

public interface SysAuditLogService {

    /**
     * 记录审计日志
     */
    void record(SysAuditLog auditLog);

    /**
     * 分页查询审计日志
     */
    IPage<SysAuditLog> pageAuditLogs(Page<SysAuditLog> page, Map<String, Object> params);

    /**
     * 记录登录日志
     */
    void recordLogin(Long userId, String username, String loginType, String clientType,
                     String ip, String userAgent, boolean success, String failReason);

    /**
     * 记录操作日志
     */
    void recordOperation(String action, String resourceType, String resourceId,
                         String requestMethod, String requestUrl, String requestParams,
                         int resultCode, String resultMsg, long duration);
}
