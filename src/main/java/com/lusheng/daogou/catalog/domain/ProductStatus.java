package com.lusheng.daogou.catalog.domain;

/**
 * 商品上下架状态。
 */
public enum ProductStatus {
    ON_SALE,
    OFF_SHELF;

    public static ProductStatus fromDatabase(String raw) {
        if ("OFF_SHELF".equalsIgnoreCase(raw)) {
            return OFF_SHELF;
        }
        return ON_SALE;
    }
}
