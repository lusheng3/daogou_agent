# Conversation Acceptance

状态：Approved

## 验收条件

1. 会话归属校验生效：不同 `accountId` 无法读取或操作他人会话。
2. 同一会话重复提交相同 `clientMessageId` 时，返回已有消息与运行快照，不新增 `USER` 消息记录。
3. `product_displays` 按 `position = 1, 2, ...` 精确保存推荐商品顺序，重读顺序完全一致。
4. 高危输入命中 `RiskControlChecker` 时，状态置为 `RISK_BLOCKED`，并在 `agent_trace_events` 落盘 `risk_control` 拦截记录。
5. SSE 流接口正常输出 `message_start` -> `content_delta` -> `message_end`，刷新查询消息列表可完整恢复 `segments`。
