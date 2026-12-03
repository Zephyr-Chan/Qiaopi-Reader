package com.qiaopi.exception;

import java.io.Serializable;

public class RestErrorResponse implements Serializable {
    private int code; // 状态码（业务码）
    private String errMessage;

    public RestErrorResponse(int code, String errMessage) {
        this.code = code;
        this.errMessage = errMessage;
    }

    public RestErrorResponse(String errMessage) {
        this.code = 500; // 默认 500
        this.errMessage = errMessage;
    }

    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }

    public String getErrMessage() { return errMessage; }
    public void setErrMessage(String errMessage) { this.errMessage = errMessage; }
}
