package com.lusheng.daogou.platform.trace;

import org.slf4j.MDC;

import java.util.UUID;

/**
 * 请求链路 Trace ID 上下文读取工具。
 */
public final class TraceContext {

    public static final String TRACE_ID_HEADER = "X-Trace-Id";
    public static final String MDC_TRACE_ID_KEY = "traceId";

    private TraceContext() {
    }

    public static String currentTraceId() {
        String traceId = MDC.get(MDC_TRACE_ID_KEY);
        if (traceId != null && !traceId.isBlank()) {
            return traceId;
        }
        return generateTraceId();
    }

    public static String generateTraceId() {
        return "trc_" + UUID.randomUUID().toString().replace("-", "").substring(0, 24);
    }
}
