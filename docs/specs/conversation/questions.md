# Conversation Questions

状态：Approved

## 阻断问题

暂无未决阻断问题。

## 已关闭问题

| ID | 问题 | 最终决定 | 状态 |
|---|---|---|---|
| CNV-Q1 | 页面刷新如何恢复图文穿插的商品卡顺序 | `chat_messages.segments_json` 保存完整有序片段，同时 `product_displays` + `product_display_items` 保存结构化 `1..N` 顺序以供记忆与加购精确定位 | CLOSED |
| CNV-Q2 | 未登录演示场景如何传递用户身份 | 支持请求头 `X-Account-Id`（缺省回退为 `demo_user`），既方便前端演示切换测试账号，也保证会话归属校验 | CLOSED |
