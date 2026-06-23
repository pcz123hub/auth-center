package com.auth.center.controller;

import com.auth.center.annotation.CheckPermission;
import com.auth.center.mapper.SysLoginRecordMapper;
import com.auth.center.model.entity.SysAuditLog;
import com.auth.center.model.entity.SysLoginRecord;
import com.auth.center.model.vo.R;
import com.auth.center.service.SysAuditLogService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
@CheckPermission("sys:audit:list")
public class AuditLogController {

    private final SysAuditLogService auditLogService;
    private final SysLoginRecordMapper loginRecordMapper;

    @GetMapping("/logs")
    public R<IPage<SysAuditLog>> logs(@RequestParam(defaultValue = "1") int page,
                                      @RequestParam(defaultValue = "10") int size,
                                      @RequestParam(required = false) Map<String, Object> params) {
        Page<SysAuditLog> pageInfo = new Page<>(page, size);
        return R.success(auditLogService.pageAuditLogs(pageInfo, params));
    }

    @GetMapping("/login-records")
    @CheckPermission("sys:audit:login-record")
    public R<IPage<SysLoginRecord>> loginRecords(@RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size,
                                                  @RequestParam(required = false) Map<String, Object> params) {
        Page<SysLoginRecord> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<SysLoginRecord> wrapper = new LambdaQueryWrapper<>();
        if (params != null) {
            String username = (String) params.get("username");
            if (username != null && !username.isEmpty()) wrapper.like(SysLoginRecord::getUsername, username);
            String loginType = (String) params.get("loginType");
            if (loginType != null && !loginType.isEmpty()) wrapper.eq(SysLoginRecord::getLoginType, loginType);
            String startTime = (String) params.get("startTime");
            String endTime = (String) params.get("endTime");
            if (startTime != null) wrapper.ge(SysLoginRecord::getCreateTime, startTime);
            if (endTime != null) wrapper.le(SysLoginRecord::getCreateTime, endTime);
        }
        wrapper.orderByDesc(SysLoginRecord::getCreateTime);
        return R.success(loginRecordMapper.selectPage(pageInfo, wrapper));
    }
}
