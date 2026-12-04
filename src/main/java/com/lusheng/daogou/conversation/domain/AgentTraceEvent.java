package com.lusheng.daogou.conversation.domain;

import java.time.Instant;

/**
 * 单节点级可观测 Trace 事件（覆盖风控、记忆筛选、Query改写、意图路由、上下文组装、ReAct 各轮与工具执行）。
 */
public record AgentTraceEvent(
        long eventId,
        String runId,
        String traceId,
        String nodeName,
        int stepOrder,
        String modelName,
        String status,
        String inputJson,
        String outputJson,
        int inputTokens,
        int outputTokens,
        long latencyMs,
        String errorMessage,
        Instant createdAt
) {
}
