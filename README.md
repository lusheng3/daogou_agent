# daogou_agent — 智能电商导购 Agent（Java 21 + Spring Boot + React）

基于 **Java 21 + Spring Boot 3.4.3** 自建轻量级 **Workflow + 受控 ReAct Runtime + 混合 RAG** 的电商智能导购系统，配套 **React + TypeScript** 一体化交互与链路观测工作台。

## 1. 技术基线

- **后端**：Java 21、Spring Boot 3.4.3、Maven、Spring JDBC、Flyway、SSE 流式输出
- **存储与检索**：MySQL 8.4（默认支持内嵌 H2 MySQL 兼容模式零依赖启动）、Redis 7.2、Lucene BM25 + 向量双路召回（支持 Milvus 适配）
- **前端工作台**：React 19、TypeScript、Vite（导购流式对话 + 商城浏览 + Trace 调试台 + 质量评测面板）

## 2. 快速开始（零外部容器开箱即跑）

无需提前启动 Docker 或配置 API Key，即可在本地执行完整测试与启动服务：

```bash
# 1. 运行自动化测试套件
./mvnw test
# Windows PowerShell:
.\mvnw.cmd test

# 2. 启动后端服务（默认端口 8080，自动执行 Flyway 迁移）
./mvnw spring-boot:run

# 3. 验证健康检查与 Trace ID 透传
curl -i -H "X-Trace-Id: demo_trace_0001" http://localhost:8080/api/v1/health
```

## 3. 使用本地 Docker 基础设施（MySQL 8.4 + Redis 7.2）

```bash
# 1. 启动容器基础设施
docker compose up -d

# 2. 复制本地配置模板并按需填入本地数据库密码或 DashScope API Key（application-local.yml 已被 Git 忽略）
cp src/main/resources/application-local.example.yml src/main/resources/application-local.yml

# 3. 使用 mysql 或 local Profile 启动
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
```

## 4. 文档导航

- [AI Coding 规范](docs/ai-coding.md)
- [项目范围](docs/project.md)
- [架构说明](docs/architecture.md)
- [项目进度](docs/progress.md)
- [技术决策](docs/decisions.md)
- [模块 Spec 目录](docs/specs/README.md)
- [测评体系说明](docs/evals/README.md)
