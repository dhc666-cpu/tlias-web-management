package com.dhc.exception;

import com.dhc.pojo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/*
* 全局异常处理器
* */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler
    public Result handleException(Exception e){
        log.error("程序出错了",e);
        return Result.error("出错了，请联系管理员");
    }

    @ExceptionHandler
    public Result handleDuplicateKeyException(DuplicateKeyException e){
        log.error("程序出错了",e);
        String message = e.getMessage();
        if (message != null && message.contains("Duplicate entry")) {
            try {
                int index = message.indexOf("Duplicate entry");
                String[] arr = message.substring(index).split(" ");
                if (arr.length > 2) {
                    return Result.error(arr[2] + "已存在");
                }
            } catch (Exception parseEx) {
                log.warn("解析DuplicateKeyException消息失败", parseEx);
            }
        }
        return Result.error("数据已存在，请勿重复操作");
    }

    @ExceptionHandler
    public Result handleIllegalArgumentException(IllegalArgumentException e){
        log.warn("参数异常: {}", e.getMessage());
        return Result.error(e.getMessage());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public Result handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e){
        log.warn("请求方法不支持: {}", e.getMessage());
        return Result.error("不支持的请求方法: " + e.getMethod());
    }

    @ExceptionHandler
    public Result handleMissingServletRequestParameterException(MissingServletRequestParameterException e){
        log.warn("缺少请求参数: {}", e.getMessage());
        return Result.error("缺少必要参数: " + e.getParameterName());
    }
}
