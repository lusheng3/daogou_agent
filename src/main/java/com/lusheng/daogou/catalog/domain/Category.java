package com.lusheng.daogou.catalog.domain;

/**
 * 商品一级品类模型。
 */
public record Category(
        String categoryCode,
        String name,
        int sortOrder
) {
}
