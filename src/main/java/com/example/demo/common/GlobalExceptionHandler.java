package com.example.demo.common;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(IllegalArgumentException.class)
    public Result<Object> handleIllArgument(IllegalArgumentException e){
        return Result.fail(400,e.getMessage(),null);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Object> handleMethodArgumentIll(MethodArgumentNotValidException e){
        return Result.fail(400,e.getBindingResult().getFieldError().getDefaultMessage(),null);
    }
}
