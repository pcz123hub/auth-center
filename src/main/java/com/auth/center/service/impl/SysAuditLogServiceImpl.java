package com.auth.center.service.impl;

import cn.hutool.core.util.StrUtil;
import com.auth.center.mapper.SysAuditLogMapper;
import com.auth.center.mapper.SysLoginRecordMapper;
import com.auth.center.model.entity.SysAuditLog;
import com.auth.center.model.entity.SysLoginRecord;
import com.auth.center.service.SysAuditLogService;
import com.auth.center.utils.SecurityUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysAuditLogServiceImpl implements SysAuditLogService {

    private final SysAuditLogMapper auditLogMapper;
    private final SysLoginRecordMapper loginRecordMapper;

    @Override
    @Async
    public void record(SysAuditLog auditLog) {
        try {
            auditLogMapper.insert(auditLog);
        } catch (Exception e) {
            log.error("记录审计日志失败", e);
        }
    }

    @Override
    public IPage<SysAuditLog> pageAuditLogs(Page<SysAuditLog> page, Map<String, Object> params) {
        LambdaQueryWrapper<SysAuditLog> wrapper = new LambdaQueryWrapper<>();
        if (params != null) {
            String logType = (String) params.get("logType");
            if (StrUtil.isNotBlank(logType)) wrapper.eq(SysAuditLog::getLogType, logType);
            String username = (String) params.get("username");
            if (StrUtil.isNotBlank(username)) wrapper.like(SysAuditLog::getUsername, username);
            String ipAddress = (String) params.get("ipAddress");
            if (StrUtil.isNotBlank(ipAddress)) wrapper.like(SysAuditLog::getIpAddress, ipAddress);
            String startTime = (String) params.get("startTime");
            String endTime = (String) params.get("endTime");
            if (StrUtil.isNotBlank(startTime)) wrapper.ge(SysAuditLog::getCreateTime, startTime);
            if (StrUtil.isNotBlank(endTime)) wrapper.le(SysAuditLog::getCreateTime, endTime);
            Integer resultCode = (Integer) params.get("resultCode");
            if (resultCode != null) wrapper.eq(SysAuditLog::getResultCode, resultCode);
        }
        wrapper.orderByDesc(SysAuditLog::getCreateTime);
        return auditLogMapper.selectPage(page, wrapper);
    }

    @Override
    @Async
    public void recordLogin(Long userId, String username, String loginType, String clientType,
                            String ip, String userAgent, boolean success, String failReason) {
        try {
            SysLoginRecord record = new SysLoginRecord();
            record.setUserId(userId);
            record.setUsername(username);
            record.setLoginType(loginType);
            record.setClientType(clientType);
            record.setIpAddress(ip);
            record.setUserAgent(userAgent);
            record.setSuccess(success ? 1 : 0);
            record.setFailReason(failReason);
            loginRecordMapper.insert(record);
        } catch (Exception e) {
            log.error("记录登录日志失败", e);
        }
    }

    @Override
    @Async
    public void recordOperation(String action, String resourceType, String resourceId,
                                String requestMethod, String requestUrl, String requestParams,
                                int resultCode, String resultMsg, long duration) {
        try {
            SysAuditLog auditLog = new SysAuditLog();
            auditLog.setLogType("OPERATION");
            auditLog.setUserId(SecurityUtils.getCurrentUserId());
            auditLog.setUsername(SecurityUtils.getCurrentUsername());
            auditLog.setClientType(SecurityUtils.getCurrentClientType());
            auditLog.setIpAddress(SecurityUtils.getClientIp(null));
            auditLog.setAction(action);
            auditLog.setResourceType(resourceType);
            auditLog.setResourceId(resourceId);
            auditLog.setRequestMethod(requestMethod);
            auditLog.setRequestUrl(requestUrl);
            auditLog.setRequestParams(requestParams);
            auditLog.setResultCode(resultCode);
            auditLog.setResultMsg(resultMsg);
            auditLog.setDuration(duration);
            auditLog.setCreateTime(LocalDateTime.now());
            auditLogMapper.insert(auditLog);
        } catch (Exception e) {
            log.error("记录操作审计日志失败", e);
        }
    }
}
