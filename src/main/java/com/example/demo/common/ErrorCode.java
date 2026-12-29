package com.example.demo.common;

public enum ErrorCode {
    BAD_REQUEST(400, "参数不合法"),
    UNAUTHORIZED(401, "未登录或Token无效"),
    FORBIDDEN(403, "无权操作"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部异常"), // <-- 最后一项必须是分号 ;
    TOO_MANY_REQUESTS(429, "请求过于频繁，请稍后再试");
    private int code;
    private String mes;
    ErrorCode(int code,String msg){
        this.code=code;
        this.mes=msg;
    }

    public int getCode() {
        return code;
    }

    public String getMes() {
        return mes;
    }
}
