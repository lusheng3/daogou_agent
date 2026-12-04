package com.lusheng.daogou.platform.trace;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 入口请求 Trace ID 过滤器：校验或生成 Trace ID，绑定 MDC 并写回响应头。
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter extends OncePerRequestFilter {

    @Override
    protected boolean shouldNotFilterAsyncDispatch() {
        return false;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        Object existingAttr = request.getAttribute(TraceContext.TRACE_ID_ATTR);
        String traceId = existingAttr instanceof String s && TraceContext.isValidTraceId(s)
                ? s
                : TraceContext.resolveOrGenerate(request.getHeader(TraceContext.TRACE_ID_HEADER));

        request.setAttribute(TraceContext.TRACE_ID_ATTR, traceId);
        response.setHeader(TraceContext.TRACE_ID_HEADER, traceId);
        MDC.put(TraceContext.MDC_TRACE_ID_KEY, traceId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(TraceContext.MDC_TRACE_ID_KEY);
        }
    }
}
