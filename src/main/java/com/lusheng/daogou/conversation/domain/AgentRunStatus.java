package com.lusheng.daogou.conversation.domain;

/**
 * Agent 单轮执行状态。
 */
public enum AgentRunStatus {
    RUNNING,
    COMPLETED,
    CANCELED,
    RISK_BLOCKED,
    FAILED
}
