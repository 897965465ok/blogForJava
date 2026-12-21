package com.jiang.blog.common;

import com.jiang.blog.exception.BlogExceptionEnum;
import lombok.Data;


// 统一 API 响应封装
@Data
public class ApiRestResponse<T> {
    private static final int SUCCESS_CODE = 200;
    private static final String SUCCESS_MESSAGE = "SUCCESS";
    private Integer code;
    private String message;
    private T result;

    // 构造指定状态码和提示信息的响应
    public ApiRestResponse(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    // 默认成功响应
    public ApiRestResponse() {
        this(SUCCESS_CODE, SUCCESS_MESSAGE);
    }

    // 返回无数据的成功响应
    public static ApiRestResponse success() {

        return new ApiRestResponse();
    }

    // 返回带数据的成功响应
    public static <T> ApiRestResponse<T> success(T result) {
        ApiRestResponse<T> response = new ApiRestResponse<>();
        response.setResult(result);
        return response;
    }

    // 构造完整响应（状态码 + 提示 + 数据）
    public ApiRestResponse(Integer code, String message, T result) {
        this.code = code;
        this.message = message;
        this.result = result;
    }

    // 返回指定状态码和信息的错误响应
    public static <T> ApiRestResponse<T> error(Integer status, String message) {
        return new ApiRestResponse(status, message);
    }

    // 根据异常枚举返回错误响应
    public static <T> ApiRestResponse<T> error(BlogExceptionEnum exceptionEnum) {
        return new ApiRestResponse(exceptionEnum.getCode(), exceptionEnum.getMes());
    }

}
