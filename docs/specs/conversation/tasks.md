# Conversation Tasks

状态：Approved

| ID | Task | 可观察行为 | 修改范围 | 验收 | 状态 |
|---|---|---|---|---|---|
| CNV-01 | 创建会话、展示卡与全链路 Trace 表迁移 | `V4` 自动建立会话、消息、有序 `display` 及运行观测表 | `V4__conversation_and_trace.sql`、领域模型与仓储 | 仓储持久化与顺序读取测试 | DONE |
| CNV-02 | 实现前置风控、客户端幂等与运行状态管理 | 重复 `client_message_id` 不重复建单，违规请求被风控拦截，支持取消运行 | `RiskControlChecker`、`ConversationService` | 单元测试与集成测试 | TODO |
| CNV-03 | 实现 SSE 流式推送器与会话/Trace REST 接口 | 支持创建会话、流式收发消息、恢复历史及查询节点级 Trace | `SseStreamPublisher`、`ConversationController`、`TraceController` | MockMvc 契约与流式恢复测试 | TODO |
