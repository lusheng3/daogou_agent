package com.lusheng.daogou.conversation.domain;

import java.time.Instant;
import java.util.List;

/**
 * 单轮助手回答中展示的有序商品集合（display）。
 */
public record ProductDisplay(
        String displayId,
        String sessionId,
        String accountId,
        long assistantMessageId,
        String runId,
        int turnIndex,
        List<DisplayItem> items,
        Instant createdAt
) {
}
