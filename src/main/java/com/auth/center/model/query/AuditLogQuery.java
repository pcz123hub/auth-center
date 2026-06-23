package com.auth.center.model.query;

import lombok.Data;

@Data
public class AuditLogQuery {
    private String logType;
    private String username;
    private String ipAddress;
    private String startTime;
    private String endTime;
    private Integer resultCode;
}

@Data
class LoginRecordQuery {
    private String username;
    private String loginType;
    private String startTime;
    private String endTime;
    private Integer success;
}
