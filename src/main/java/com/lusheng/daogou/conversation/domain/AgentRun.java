package com.lusheng.daogou.conversation.domain;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 单次用户请求触发的 Agent 执行全周期记录。
 */
public record AgentRun(
        String runId,
        String traceId,
        String sessionId,
        String accountId,
        long userMessageId,
        Long assistantMessageId,
        AgentRunStatus status,
        String rawQuery,
        String rewrittenQuery,
        String domain,
        String action,
        String sceneOption,
        String finalResponse,
        int modelCalls,
        int productSearches,
        int totalInputTokens,
        int totalOutputTokens,
        BigDecimal estimatedCostUsd,
        long latencyMs,
        Instant createdAt,
        Instant completedAt
) {
}
