package com.lusheng.daogou.common.error;

import java.time.Instant;
import java.util.List;

/**
 * 统一 API 错误响应结构。
 */
public record ErrorResponse(
        String code,
        String message,
        String traceId,
        List<FieldErrorDetail> details,
        Instant timestamp
) {
}
