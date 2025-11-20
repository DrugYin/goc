package com.creative.backend.exception;

import com.creative.backend.exception.enums.GlobalErrorCodeEnum;

/**
 * 业务异常工具类
 * @author LiChongWei
 * @date 2025/11/20
 * @description 提供便捷的业务异常抛出方法
 */
public class BusinessException {

    /**
     * 抛出业务异常
     * @param message 异常信息
     */
    public static void throwException(String message) {
        throw new ServerException(message);
    }

    /**
     * 抛出业务异常
     * @param code 错误码
     * @param message 异常信息
     */
    public static void throwException(Long code, String message) {
        throw new ServerException(code, message);
    }

    /**
     * 抛出业务异常
     * @param errorCode 错误码枚举
     */
    public static void throwException(GlobalErrorCodeEnum errorCode) {
        throw new ServerException(errorCode);
    }

    /**
     * 抛出业务异常
     * @param errorCode 错误码枚举
     * @param message 自定义异常信息
     */
    public static void throwException(GlobalErrorCodeEnum errorCode, String message) {
        throw new ServerException(errorCode, message);
    }

    /**
     * 条件抛出异常
     * @param condition 条件
     * @param message 异常信息
     */
    public static void throwIf(boolean condition, String message) {
        if (condition) {
            throwException(message);
        }
    }

    /**
     * 条件抛出异常
     * @param condition 条件
     * @param errorCode 错误码枚举
     */
    public static void throwIf(boolean condition, GlobalErrorCodeEnum errorCode) {
        if (condition) {
            throwException(errorCode);
        }
    }

    /**
     * 对象为空时抛出异常
     * @param obj 检查对象
     * @param message 异常信息
     */
    public static void throwIfNull(Object obj, String message) {
        if (obj == null) {
            throwException(message);
        }
    }

    /**
     * 对象为空时抛出异常
     * @param obj 检查对象
     * @param errorCode 错误码枚举
     */
    public static void throwIfNull(Object obj, GlobalErrorCodeEnum errorCode) {
        if (obj == null) {
            throwException(errorCode);
        }
    }

    /**
     * 字符串为空时抛出异常
     * @param str 检查字符串
     * @param message 异常信息
     */
    public static void throwIfEmpty(String str, String message) {
        if (str == null || str.trim().isEmpty()) {
            throwException(message);
        }
    }

    /**
     * 字符串为空时抛出异常
     * @param str 检查字符串
     * @param errorCode 错误码枚举
     */
    public static void throwIfEmpty(String str, GlobalErrorCodeEnum errorCode) {
        if (str == null || str.trim().isEmpty()) {
            throwException(errorCode);
        }
    }
}