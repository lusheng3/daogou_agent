package com.lusheng.daogou.conversation.domain;

import java.time.Instant;
import java.util.List;

/**
 * 会话内单条用户或助手消息记录。
 */
public record ChatMessage(
        long messageId,
        String sessionId,
        String accountId,
        String clientMessageId,
        String role,
        int turnIndex,
        String content,
        List<AgentSegment> segments,
        Instant createdAt
) {
}
