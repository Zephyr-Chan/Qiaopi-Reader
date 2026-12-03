package com.qiaopi.exception;

public enum CommonError {
    PARAMS_ERROR("参数错误"),
    SYSTEM_ERROR("系统异常"),
    OBJECT_NULL("对象为空");

    private final String errMessage;

    CommonError(String errMessage) {
        this.errMessage = errMessage;
    }

    public String getErrMessage() {
        return errMessage;
    }
}
