# Agent Entry

编码前按顺序阅读：

1. `docs/ai-coding.md`
2. `docs/project.md`
3. `docs/architecture.md`
4. `docs/progress.md`
5. 当前模块的 `docs/specs/<module>/` 下全部文件

## Coding Authorization Gate

默认只进行分析、设计、文档和 Spec 工作，不修改代码。

只有用户明确说出以下意思时，才允许进入编码：

- “开始写代码”
- “实现这个 Task”
- “执行 `FND-01`”
- 明确要求创建或修改代码、配置、SQL、脚本或依赖

以下指令不构成编码授权：

- “继续”
- “下一步”
- “怎么做”
- “你觉得应该做什么”
- 对方案或文档的普通确认

进入编码前必须先：

1. 说明将修改的文件和范围。
2. 说明对应 Task 和验收条件。
3. 等待用户明确授权。

没有明确授权时，禁止创建或修改以下内容：

- `src/**`
- `pom.xml`
- `compose.yaml` 或 `docker-compose.yml`
- 数据库迁移 SQL
- 运行配置
- Shell、PowerShell 或其他可执行脚本

允许在未授权编码时进行：

- 读取代码和文档
- 分析问题
- 编写或修改 `docs/**` 和 Spec
- 更新 `progress.md`、`questions.md`、`decisions.md`
- 运行只读检查或不会改变仓库状态的验证命令

## Non-negotiable Rules

- 没有已确认的 Spec，不写业务代码。
- 没有用户明确编码授权，不修改任何代码或运行配置。
- 一次只实现一个 Task，一个 Task 对应一个可验证行为。
- 只修改当前 Task 范围内的代码和文档。
- 关键问题未关闭时停止实现，并把问题写入 `questions.md`。
- 不静默改变需求、接口、数据模型、事务边界或幂等规则。
- 完成任务后运行 `tasks.md` 指定的测试和验收命令。
- 完成任务后更新 `docs/progress.md`；重要取舍更新 `docs/decisions.md`。
- 一个 Task 一个 Commit，不把无关重构混入当前提交。
- 不在仓库中提交密钥、Token、密码、个人数据和本地环境配置。
- 不把未实现的能力描述为已完成，不编造测评指标。

## Stop Conditions

出现以下任一情况时停止编码：

- Spec 中存在阻断级未决问题。
- 发现需求与架构冲突。
- 需要跨模块改动但 Spec 未覆盖。
- 验收条件无法执行。
- 测试失败原因无法定位。
