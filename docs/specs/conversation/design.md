# Conversation Design

状态：Approved

## 1. 包结构

```text
com.lusheng.daogou.conversation
  api            # ConversationController, TraceController, SSE 请求/响应 DTO
  application    # ConversationService, RiskControlChecker, SseStreamPublisher, MessageTurnHandler
  domain         # ChatSession, ChatMessage, ProductDisplay, DisplayItem, AgentRun, AgentTraceEvent, AgentSegment
  infrastructure # JdbcConversationRepository
```

## 2. 数据表设计（Flyway `V4__conversation_and_trace.sql`）

- `chat_sessions`：`session_id`、`account_id`、`title`、`summary`、`created_at`、`updated_at`
- `chat_messages`：`message_id`、`session_id`、`account_id`、`client_message_id`、`role`、`turn_index`、`content`、`segments_json`、`created_at`（唯一索引 `(session_id, client_message_id)`）
- `product_displays`：`display_id`、`session_id`、`account_id`、`assistant_message_id`、`run_id`、`turn_index`、`created_at`
- `product_display_items`：`id`、`display_id`、`position`（从 1 开始的有序位次）、`product_id`、`recommended_sku_id`、`title_snapshot`、`price_snapshot`、`recommend_reason`
- `agent_runs`：`run_id`、`trace_id`、`session_id`、`account_id`、`user_message_id`、`assistant_message_id`、`status`、`raw_query`、`rewritten_query`、`domain`、`action`、`scene_option`、`final_response`、`model_calls`、`product_searches`、`total_input_tokens`、`total_output_tokens`、`estimated_cost_usd`、`latency_ms`、`created_at`、`completed_at`
- `agent_trace_events`：`event_id`、`run_id`、`trace_id`、`node_name`、`step_order`、`model_name`、`status`、`input_json`、`output_json`、`input_tokens`、`output_tokens`、`latency_ms`、`error_message`、`created_at`

## 3. 核心一致性与流式契约

1. **事务边界**：收到用户请求时，在同一事务内完成 `client_message_id` 幂等检查、写入 `USER` 消息与创建 `RUNNING` 状态的 `agent_run`。
2. **风控前置**：`RiskControlChecker` 检查被封禁账号与高危越狱/刷单/导流规则，命中则标记 `RISK_BLOCKED`，记录 `risk_control` Trace 节点并返回安全提示。
3. **SSE 单一有序段模型**：流式输出通过 `SseEmitter` 发送标准 `event: <type>\ndata: <json>\n\n`，并将最终有序 `segments`（`thinking`、`text`、`product_card`、`comparison`、`citation`、`cart_state`、`warning`）落盘至 `chat_messages.segments_json`，确保刷新页面后顺序 100% 一致。
4. **可插拔编排接口**：定义 `MessageTurnHandler` SPI；在 `agent-runtime` 接入前提供默认占位实现，后续由完整 `Workflow + ReAct` 编排器接管。
