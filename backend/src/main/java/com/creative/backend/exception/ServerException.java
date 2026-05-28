package com.creative.backend.exception;

import com.creative.backend.exception.IErrorCode;
import com.creative.backend.exception.enums.GlobalErrorCodeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author LiChongWei
 * @date 2025/11/12 16:41
 * @description 自定义业务异常
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ServerException extends RuntimeException {

    private Long code;

    private String message;

    public ServerException() {
        super();
    }

    public ServerException(String message) {
        super(message);
        this.code = GlobalErrorCodeEnum.FAILED.getCode();
        this.message = message;
    }

    public ServerException(Long code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public ServerException(IErrorCode errorCode) {
        this(errorCode.getCode(), errorCode.getMessage());
    }

    public ServerException(IErrorCode errorCode, String message) {
        this(errorCode.getCode(), message);
    }

    public ServerException(String message, Throwable cause) {
        super(message, cause);
        this.message = message;
    }

    public ServerException(Long code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
    }
}
