package com.example.meetingroom.common;

import lombok.Getter;

/**
 * 业务异常：用于业务逻辑中主动抛出异常（如预定冲突、权限不足）
 * 由全局异常处理器统一捕获并转为友好提示
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        super(message);
        // 业务异常默认 400（客户端可预期的错误），与系统异常 500 区分
        this.code = StatusCode.PARAM_ERROR;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
