package com.creative.backend.pojo;

import com.creative.backend.exception.IErrorCode;
import com.creative.backend.exception.enums.GlobalErrorCodeEnum;
import lombok.Data;

/**
 * @author LiChongWei
 * @date 2025/11/12 16:34
 * @description
 */
@Data
public class ResponseResult<T> {

    private Long code;

    private T data;

    private String message;

    public static <T> ResponseResult<T> success(Long code, String message, T result) {
        return new ResponseResult<>(){{
            setCode(code);
            setMessage(message);
            setData(result);
        }};
    }

    public static <T> ResponseResult<T> success(String message, T result) {
        return success(GlobalErrorCodeEnum.SUCCESS.getCode(), message, result);
    }

    public static <T> ResponseResult<T> success(T result) {
        return success(GlobalErrorCodeEnum.SUCCESS.getMessage(), result);
    }

    public static <T> ResponseResult<T> success() {
        return success(GlobalErrorCodeEnum.SUCCESS.getMessage(), null);
    }

    public static <T> ResponseResult<T> fail(long code, String message) {
        return success(code, message, null);
    }

    public static <T> ResponseResult<T> fail(IErrorCode iErrorCode) {
        return success(iErrorCode.getCode(), iErrorCode.getMessage(), null);
    }

    public static <T> ResponseResult<T> fail(IErrorCode iErrorCode, String message) {
        return success(iErrorCode.getCode(), message, null);
    }

    public static <T> ResponseResult<T> fail(String message) {
        return fail(GlobalErrorCodeEnum.FAILED.getCode(), message);
    }
}
