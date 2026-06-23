package com.auth.center.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(com.auth.center.enums.ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    public BusinessException(com.auth.center.enums.ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }
}
