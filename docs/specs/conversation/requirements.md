# Conversation Requirements

状态：Approved

## 1. 目标

建立导购会话（`session`）、消息（`message`）、有序展示商品卡（`display`）、Agent 执行记录（`agent_run`）、全链路节点观测（`agent_trace_event`）、前置确定性风控（`RiskControlChecker`）与 SSE 流式事件推送基础设施。

## 2. In Scope

- 会话、消息、商品展示顺序表、运行与 Trace 事件表 Flyway 迁移（`V4`）。
- 前置风控节点：校验账号状态与可配置高危输入词表/正则规则，命中时直接拦截并返回安全文案，不消耗下游模型调用。
- 客户端消息幂等（`client_message_id`）：同一会话重复提交相同 `client_message_id` 时不重复创建消息或执行工具，直接重放已完成快照。
- 有序商品展示卡持久化（`product_displays` + `product_display_items`）：按 `1..N` 位置保存每次推荐展示的商品顺序，支撑页面刷新恢复与后续多轮“第二款”指代定位。
- 运行取消机制（`POST /api/v1/runs/{runId}/cancel`）与每步取消检查。
- 统一 SSE 事件流协议（`message_start`、`status`、`thinking_delta`、`content_delta`、`block_delta`、`followups`、`message_end`、`error`）。
- 会话历史恢复与全链路 Trace 查询 REST API（供前端工作台与评测模块使用）。

## 3. Out of Scope

- 短期记忆模型筛选与长期偏好合并（由 `memory` 模块负责）。
- Query 改写、意图路由与 ReAct 循环（由 `query-rewrite`、`intent`、`agent-runtime` 模块负责，本模块定义可插拔的 `MessageTurnHandler` 接口供其接入）。
