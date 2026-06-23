package com.auth.center.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("sys_audit_log")
public class SysAuditLog implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String logType;

    private Long userId;

    private String username;

    private String clientType;

    private String ipAddress;

    private String requestMethod;

    private String requestUrl;

    private String requestParams;

    private String action;

    private String resourceType;

    private String resourceId;

    private Integer resultCode;

    private String resultMsg;

    private Long duration;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
