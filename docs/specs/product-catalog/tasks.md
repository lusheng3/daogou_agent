# Product Catalog Tasks

状态：Approved

| ID | Task | 可观察行为 | 修改范围 | 验收 | 状态 |
|---|---|---|---|---|---|
| CAT-01 | 创建商品目录表与导购种子数据 | 启动后自动建表并灌入 5 大品类商品与多规格 SKU | `V2__product_catalog.sql`、`V3__seed_catalog_data.sql` | Flyway 迁移与数据量校验测试 | TODO |
| CAT-02 | 实现商品仓储、硬条件过滤与 SKU 解析服务 | 支持排除属性、预算核验与模糊规格歧义检测 | `com.lusheng.daogou.catalog.{domain,infrastructure,application}` | 单元与组件集成测试 | TODO |
| CAT-03 | 提供商品与 SKU 查询 REST 接口 | 前端与调用方可查询品类、商品详情及 SKU 列表 | `CatalogController` 及 DTO、Web 测试 | MockMvc 契约测试 | TODO |
