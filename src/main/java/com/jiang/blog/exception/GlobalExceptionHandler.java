package com.jiang.blog.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.util.SaResult;
import com.jiang.blog.common.ApiRestResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import javax.validation.ConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

// 全局异常处理，统一将系统异常/业务异常转为 ApiRestResponse 返回
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // 兜底处理未捕获的系统异常
    @ExceptionHandler(Exception.class)
    public Object handleException(Exception e) {
        log.error("Default Exception:", e);
        return ApiRestResponse.error(BlogExceptionEnum.SYSTEM_ERROR);
    }

    // 处理自定义业务异常
    @ExceptionHandler(BlogException.class)
    public Object handleMallException(BlogException e) {
        log.error("BlogException Exception:", e);
        return ApiRestResponse.error(e.getCode(), e.getMessage());
    }

    // 处理无权限异常
    @ExceptionHandler(NotPermissionException.class)
    public Object handleNotPermissionException(NotPermissionException e) {
        log.warn("NotPermissionException: {}", e.getMessage());
        return ApiRestResponse.error(e.getCode(), e.getMessage());
    }

    // 处理 @RequestBody 参数校验失败异常
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiRestResponse handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        log.warn("MethodArgumentNotValidException: {}", e.getMessage());
        return handleBindingResult(e.getBindingResult());
    }

    // 处理单参数校验失败异常
    @ExceptionHandler(ConstraintViolationException.class)
    public ApiRestResponse handleConstraintViolationException(ConstraintViolationException e) {
        log.warn("ConstraintViolationException: {}", e.getMessage());
        return ApiRestResponse.error(BlogExceptionEnum.REQUEST_PARAM_ERROR.getCode(), e.getMessage());
    }

    // 处理 Sa-Token 未登录异常
    @ExceptionHandler(NotLoginException.class)
    public ApiRestResponse handlerNotLoginException(NotLoginException e) {
        return ApiRestResponse.error(e.getCode(), e.getMessage());
    }

    // 提取校验错误信息列表
    private ApiRestResponse handleBindingResult(BindingResult result) {
        List<String> list = new ArrayList<>();
        if (result.hasErrors()) {
            List<ObjectError> allErrors = result.getAllErrors();
            for (int i = 0; i < allErrors.size(); i++) {
                ObjectError objectError = allErrors.get(i);
                String message = objectError.getDefaultMessage();
                list.add(message);
            }
        }
        if (list.size() == 0) {
            return ApiRestResponse.error(BlogExceptionEnum.REQUEST_PARAM_ERROR);
        }
        return ApiRestResponse.error(BlogExceptionEnum.REQUEST_PARAM_ERROR.getCode(), list.toString());
    }
}
