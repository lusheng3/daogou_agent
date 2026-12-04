package com.lusheng.daogou.common.error;

/**
 * 安全的字段级校验错误明细。
 */
public record FieldErrorDetail(
        String field,
        String reason
) {
}
