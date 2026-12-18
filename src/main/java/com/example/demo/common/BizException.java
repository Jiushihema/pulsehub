package com.example.demo.common;

public class BizException extends RuntimeException{
    private final  int code ;
    public BizException(ErrorCode errorcode,String msg){
        super(msg);
        this.code=errorcode.getCode();
    }

    public int getCode() {
        return code;
    }
}
