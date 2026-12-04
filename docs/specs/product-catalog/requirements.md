# Product Catalog Requirements

状态：Approved

## 1. 目标

建立商品、SKU、价格、库存与结构化属性事实底座，保证 Agent 推荐、比较、加购与 RAG 回库校验均以实时关系数据库为准。

## 2. In Scope

- 品类（`categories`）、商品（`products`）、可售规格（`product_skus`）表结构与 Flyway 迁移。
- 覆盖核心验收场景（通勤耳机、宽脚跑鞋、电饭煲、通勤穿搭、修护护肤）的演示种子数据。
- 按硬条件（品类、最高/最低价、仅在售有货、排除属性 `excludeAttributes`）筛选商品。
- 按商品 ID 批量实时回源核对上下架、最低可买价与可用 SKU 列表。
- 根据颜色、尺码/容量定位唯一 SKU，当规格不足以唯一确定 SKU 时返回候选集供澄清。
- 商品列表、商品详情、商品 SKU 查询 REST API（供前端商城与卡片交互复用）。

## 3. Out of Scope

- 向量索引与语义相关性排序（由 `rag` 模块负责）。
- 购物车扣减与操作幂等（由 `cart-operation` 模块负责）。
- 商家后台商品编辑界面。

## 4. 行为要求

- 下架商品（`OFF_SHELF`）不进入默认推荐候选，但按 ID 回查旧 `display` 时可明确返回其已下架状态。
- 硬条件排除（如 `wearing_type = in_ear` 或 `price > priceMax`）由服务端精确执行，绝不为凑齐数量混入违规商品。
- 价格统一采用 `BigDecimal`（分/元精确两位小数），禁止浮点数精度误差。
