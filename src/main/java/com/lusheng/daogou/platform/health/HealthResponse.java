package com.lusheng.daogou.platform.health;

import java.time.Instant;
import java.util.Map;

/**
 * 业务健康检查响应结构。
 */
public record HealthResponse(
        String status,
        String application,
        String traceId,
        Instant timestamp,
        Map<String, String> components
) {
}
