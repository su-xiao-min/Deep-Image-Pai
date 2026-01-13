package com.suxiaomin.deepimagepai.exception;

/**
 * 无效元数据异常
 */
public class InvalidMetadataException extends RuntimeException {

    public InvalidMetadataException(String message) {
        super(message);
    }

    public InvalidMetadataException(String message, Throwable cause) {
        super(message, cause);
    }
}
