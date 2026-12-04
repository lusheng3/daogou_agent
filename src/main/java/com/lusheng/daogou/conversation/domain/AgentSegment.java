package com.lusheng.daogou.conversation.domain;

import java.util.Map;

/**
 * 面向流式推送与页面恢复的统一有序内容片段（thinking / text / product_card / comparison / citation / cart_state / warning）。
 */
public record AgentSegment(
        String type,
        String content,
        Map<String, Object> payload
) {
    public static AgentSegment text(String content) {
        return new AgentSegment("text", content, Map.of());
    }

    public static AgentSegment thinking(String stepId, String title, String status, String summary) {
        return new AgentSegment("thinking", summary, Map.of(
                "stepId", stepId,
                "title", title,
                "status", status
        ));
    }

    public static AgentSegment block(String blockType, Map<String, Object> payload) {
        return new AgentSegment(blockType, "", payload == null ? Map.of() : payload);
    }
}
