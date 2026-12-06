package com.example.demo.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(IllegalArgumentException.class)
    public Result<Object> handleIllArgument(IllegalArgumentException e){
        log.warn("参数不支持：{}",e.getMessage());
        return Result.fail(400,e.getMessage(),null);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Object> handleMethodArgumentIll(MethodArgumentNotValidException e){
        log.error("参数错误",e);
        return Result.fail(400,e.getBindingResult().getFieldError().getDefaultMessage(),null);
    }
}
