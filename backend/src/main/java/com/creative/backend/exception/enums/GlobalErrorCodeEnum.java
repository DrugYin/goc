package com.creative.backend.exception.enums;

import com.creative.backend.exception.IErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author LiChongWei
 * @date 2025/11/12 16:45
 * @description 全局错误码枚举
 */
@Getter
@AllArgsConstructor
public enum GlobalErrorCodeEnum implements IErrorCode {
    // 成功
    SUCCESS(200L, "操作成功"),
    
    // 客户端错误 4xx
    BAD_REQUEST(400L, "请求参数错误"),
    UNAUTHORIZED(401L, "未授权访问"),
    FORBIDDEN(403L, "禁止访问"),
    NOT_FOUND(404L, "资源不存在"),
    METHOD_NOT_ALLOWED(405L, "请求方法不允许"),
    
    // 业务错误
    FAILED(500L, "操作失败"),
    PROBLEM_NOT_FOUND(1001L, "题目不存在"),
    USER_NOT_FOUND(1002L, "用户不存在"),
    INVALID_PARAMETER(1003L, "参数无效"),
    DATA_DUPLICATE(1004L, "数据已存在"),
    
    // 系统错误 5xx
    INTERNAL_SERVER_ERROR(500L, "系统内部错误"),
    SERVICE_UNAVAILABLE(503L, "服务暂不可用"),
    
    // 数据库错误
    DATABASE_ERROR(2001L, "数据库操作失败"),
    DATA_NOT_FOUND(2002L, "数据不存在"),
    
    // 缓存错误
    CACHE_ERROR(3001L, "缓存操作失败"),
    
    // 文件操作错误
    FILE_UPLOAD_ERROR(4001L, "文件上传失败"),
    FILE_DOWNLOAD_ERROR(4002L, "文件下载失败"),
    FILE_NOT_FOUND(4003L, "文件不存在"),
    
    // 业务逻辑错误
    BUSINESS_ERROR(5001L, "业务逻辑错误"),
    PERMISSION_DENIED(5002L, "权限不足"),
    OPERATION_NOT_ALLOWED(5003L, "操作不被允许")
    ;

    private final Long code;

    private final String message;
}
