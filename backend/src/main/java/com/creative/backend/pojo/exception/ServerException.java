package com.creative.backend.pojo.exception;

/**
 * @author LiChongWei
 * @date 2025/11/12 16:41
 * @description
 */
public class ServerException extends RuntimeException {

    private Long code;

    private String message;

    public ServerException(IErrorCode errorCode) {
        this.code = errorCode.getCode();
        this.message = errorCode.getMessage();
    }
}
