package com.lusheng.daogou.catalog.application;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 商品结构化硬条件过滤参数。
 */
public record CatalogFilterQuery(
        String categoryCode,
        String keyword,
        BigDecimal priceMin,
        BigDecimal priceMax,
        boolean inStockOnly,
        Map<String, List<String>> includeAttributes,
        Map<String, List<String>> excludeAttributes,
        Integer limit
) {
    public static CatalogFilterQuery defaultOnSale() {
        return new CatalogFilterQuery(null, null, null, null, false, Map.of(), Map.of(), 50);
    }
}
