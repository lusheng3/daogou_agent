# Product Catalog Acceptance

状态：Approved

## 验收条件

1. Flyway 成功执行 `V2` 与 `V3`，包含耳机、跑鞋（含 `888`、`999`）、电饭煲、通勤穿搭、护肤 5 大品类及多规格 SKU。
2. 查询 `category=headphones, priceMax=500, excludeAttributes={wearing_type:[in_ear]}, inStockOnly=true` 时，返回开放式/骨传导/头戴式合格商品，绝不包含入耳式（`104`）和超预算旗舰款（`105`）。
3. 对多尺码商品只传 `color=黑色` 未传尺码时，`resolveSku` 返回 `AMBIGUOUS` 及候选 SKU 列表；同时传 `color=黑色, sizeSpec=42码` 时唯一解析到目标 SKU。
4. `GET /api/v1/products`、`GET /api/v1/products/{id}`、`GET /api/v1/products/{id}/skus` 全部通过 MockMvc 测试并返回 `X-Trace-Id`。
