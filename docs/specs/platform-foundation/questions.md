# Platform Foundation Questions

状态：Approved

## 阻断问题

暂无未决阻断问题。

## 非阻断问题

暂无未决非阻断问题。

## 已关闭问题

| ID | 问题 | 最终决定 | 状态 |
|---|---|---|---|
| Q-01 | Java 基础包名使用什么 | 使用 `com.lusheng.daogou`，后续按业务能力拆分 `platform`、`common`、`catalog`、`conversation`、`memory`、`routing`、`agent`、`tool`、`rag`、`cart`、`evaluation` 子包 | CLOSED |
| Q-02 | Spring Boot 精确版本使用哪个 | 锁定为 `3.4.3`（适配 Java 21 LTS） | CLOSED |
| Q-03 | Foundation 阶段是否启动 MySQL 和 Redis 容器 | `compose.yaml` 包含 `MySQL 8.4` 与 `Redis 7.2`；同时提供 `H2 (MySQL 兼容模式)` 测试与本地无容器回退配置，保证单测与无 Docker 环境开箱可跑；`Milvus` 在 `rag` 模块引入 | CLOSED |
| Q-04 | 是否使用 Maven Wrapper | 提供 `mvnw`、`mvnw.cmd` 与 `.mvn/wrapper/maven-wrapper.properties` | CLOSED |
| Q-05 | Actuator 是否对外暴露 | Actuator 仅暴露 `health,info`；业务侧提供 `GET /api/v1/health` 返回 `status`、`traceId` 与组件状态摘要 | CLOSED |
