# Product Catalog Questions

状态：Approved

## 阻断问题

暂无未决阻断问题。

## 已关闭问题

| ID | 问题 | 最终决定 | 状态 |
|---|---|---|---|
| CAT-Q1 | 商品 ID 采用数值还是字符串 | `product_id` 采用 `BIGINT`（直接兼容架构文档示例 `888`、`999`），`sku_id` 采用语义清晰的 `VARCHAR(64)`（如 `SKU_999_BLK_42`） | CLOSED |
| CAT-Q2 | 商品动态属性如何存储与过滤 | 使用 `attributes_json` 存储品类维度属性（如 `wearing_type`、`foot_width_fit`），由 `CatalogService` 解析并执行精确包含/排除校验，兼容 MySQL 8 与 H2 | CLOSED |
