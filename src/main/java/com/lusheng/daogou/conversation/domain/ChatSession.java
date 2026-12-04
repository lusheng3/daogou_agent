package com.lusheng.daogou.conversation.domain;

import java.time.Instant;

/**
 * 连续对话会话实体。
 */
public record ChatSession(
        String sessionId,
        String accountId,
        String title,
        String summary,
        Instant createdAt,
        Instant updatedAt
) {
}
