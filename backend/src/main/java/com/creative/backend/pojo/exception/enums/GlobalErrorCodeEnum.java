package com.creative.backend.pojo.exception.enums;

import com.creative.backend.pojo.exception.IErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author LiChongWei
 * @date 2025/11/12 16:45
 * @description
 */
@Getter
@AllArgsConstructor
public enum GlobalErrorCodeEnum implements IErrorCode {
    SUCCESS(200L, "成功"),
    FAILED(400L, "失败"),
    PROBLEM_NOT_FOUND(404L, "题目不存在")
    ;

    private final Long code;

    private final String message;
}
