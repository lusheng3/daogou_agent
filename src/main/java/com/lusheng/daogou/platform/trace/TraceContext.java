package com.lusheng.daogou.platform.trace;

import org.slf4j.MDC;

import java.util.UUID;
import java.util.regex.Pattern;

/**
 * 请求链路 Trace ID 校验、生成与 MDC 上下文工具。
 */
public final class TraceContext {

    public static final String TRACE_ID_HEADER = "X-Trace-Id";
    public static final String TRACE_ID_ATTR = TraceContext.class.getName() + ".TRACE_ID";
    public static final String MDC_TRACE_ID_KEY = "traceId";

    private static final Pattern VALID_TRACE_ID = Pattern.compile("^[A-Za-z0-9_-]{8,64}$");

    private TraceContext() {
    }

    public static boolean isValidTraceId(String candidate) {
        return candidate != null && VALID_TRACE_ID.matcher(candidate).matches();
    }

    public static String resolveOrGenerate(String incomingHeader) {
        if (isValidTraceId(incomingHeader)) {
            return incomingHeader;
        }
        return generateTraceId();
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
