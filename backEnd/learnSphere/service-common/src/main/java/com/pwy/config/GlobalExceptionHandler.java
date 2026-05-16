package com.pwy.config;

import com.pwy.common.CustomException;
import com.pwy.common.Result;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.nio.file.AccessDeniedException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(CustomException.class)
    public Result handleCustomException(CustomException e) {
        e.printStackTrace();
        return Result.error(e.getCode(),e.getMessage());
    }



    @ExceptionHandler(NullPointerException.class)
    public Result handleRuntimeException(NullPointerException e) {
        e.printStackTrace();
        return Result.error("服务器异常！");
    }
    @ExceptionHandler(HttpMessageNotReadableException.class) //处理前端传来的不正确的数据类型
    public Result handleHttpMessageNotReadableException(HttpMessageNotReadableException e){
        e.printStackTrace();
        return Result.error("数据传入非法！");
    }
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result handleMissingServletRequestParameterException(MissingServletRequestParameterException e){
        e.printStackTrace();
        return Result.error("数据传入不完整！");
    }
}
