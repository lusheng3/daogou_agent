# Product Catalog Design

状态：Approved

## 1. 包结构

```text
com.lusheng.daogou.catalog
  api          # CatalogController 与响应 DTO
  application  # CatalogService 与查询条件模型
  domain       # Product, ProductSku, ProductStatus, SkuResolutionResult
  infrastructure # JdbcCatalogRepository
```

## 2. 数据模型（Flyway `V2` & `V3`）

### `categories`
- `category_code` (`VARCHAR(64)` PK)：如 `headphones`、`running_shoes`、`appliances`、`apparel`、`skincare`
- `name` (`VARCHAR(128)`)
- `sort_order` (`INT`)

### `products`
- `product_id` (`BIGINT` PK)：显式支持面试示例 ID（如 `888`、`999`）及分类商品 ID
- `category_code` (`VARCHAR(64)`)
- `title` (`VARCHAR(200)`)
- `brand` (`VARCHAR(64)`)
- `model_name` (`VARCHAR(128)`)
- `shop_name` (`VARCHAR(128)`)
- `status` (`VARCHAR(32)`)：`ON_SALE` / `OFF_SHELF`
- `min_price` (`DECIMAL(10,2)`)
- `cover_image` (`VARCHAR(512)`)
- `summary` (`VARCHAR(500)`)
- `attributes_json` (`TEXT`)：键值 JSON（如 `wearing_type: open_ear/in_ear`、`foot_width_fit: wide_2e/standard`、`multi_device: record_multi_connect_one`）
- `tags_json` (`TEXT`)：展示标签数组

### `product_skus`
- `sku_id` (`VARCHAR(64)` PK)
- `product_id` (`BIGINT` INDEX)
- `sku_name` (`VARCHAR(128)`)
- `color` (`VARCHAR(64)`)
- `size_spec` (`VARCHAR(64)`)：尺码/容量/套装规格（如 `42码`、`标准版`、`40ml`）
- `price` (`DECIMAL(10,2)`)
- `stock` (`INT`)
- `status` (`VARCHAR(32)`)：`ACTIVE` / `DISABLED`

## 3. 核心服务契约

- `CatalogService.searchByStructuredFilters(CatalogFilterQuery query)`：执行品类、预算上限（基于当前可购买有货 SKU 实时价格 `<= priceMax`）、库存（`stock > 0`）与 `excludeAttributes` 精确过滤。
- `CatalogService.verifyCandidates(Collection<Long> productIds, CatalogFilterQuery hardConstraints)`：供 RAG 双路召回融合后回库实时核验价格、库存与硬排除条件。
- `CatalogService.resolveSku(Long productId, String color, String sizeSpec)`：
  - 若唯一匹配在售有货 SKU -> `RESOLVED`
  - 若颜色匹配多个容量/尺码（如只说“黑色”但存在 `40码`/`42码` 或 `标准版`/`套装版`） -> `AMBIGUOUS` 并附可选规格列表
  - 若无匹配或库存为 0 -> `NOT_AVAILABLE`

## 4. REST API

- `GET /api/v1/categories`
- `GET /api/v1/products?category=&keyword=&priceMax=&inStockOnly=`
- `GET /api/v1/products/{productId}`
- `GET /api/v1/products/{productId}/skus`
