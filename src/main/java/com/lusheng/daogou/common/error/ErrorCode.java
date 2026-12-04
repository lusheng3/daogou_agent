package com.lusheng.daogou.common.error;

import org.springframework.http.HttpStatus;

/**
 * 全局稳定错误码枚举。
 */
public enum ErrorCode {

    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "Request validation failed"),
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "Bad request"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Authentication required"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "Access denied"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "Requested resource not found"),
    CONFLICT(HttpStatus.CONFLICT, "Resource state conflict"),
    RISK_BLOCKED(HttpStatus.FORBIDDEN, "Request blocked by risk control policy"),
    RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "Too many requests"),
    SKU_AMBIGUOUS(HttpStatus.UNPROCESSABLE_ENTITY, "Product SKU specification requires clarification"),
    OUT_OF_STOCK(HttpStatus.CONFLICT, "Selected SKU has insufficient stock"),
    TOOL_EXECUTION_ERROR(HttpStatus.BAD_GATEWAY, "Downstream tool execution failed"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");

    private final HttpStatus httpStatus;
    private final String defaultMessage;

    ErrorCode(HttpStatus httpStatus, String defaultMessage) {
        this.httpStatus = httpStatus;
        this.defaultMessage = defaultMessage;
    }

    public HttpStatus httpStatus() {
        return httpStatus;
    }

    public String defaultMessage() {
        return defaultMessage;
    }
}
