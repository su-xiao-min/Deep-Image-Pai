package com.suxiaomin.deepimagepai.exception;

/**
 * OCR 处理异常
 */
public class OcrException extends RuntimeException {

    public OcrException(String message) {
        super(message);
    }

    public OcrException(String message, Throwable cause) {
        super(message, cause);
    }
}
