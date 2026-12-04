package com.lusheng.daogou.catalog.domain;

import java.math.BigDecimal;

/**
 * 可售 SKU 规格与实时价格库存。
 */
public record ProductSku(
        String skuId,
        long productId,
        String skuName,
        String color,
        String sizeSpec,
        BigDecimal price,
        int stock,
        String status
) {
    public boolean isActive() {
        return "ACTIVE".equalsIgnoreCase(status);
    }

    public boolean isPurchasable() {
        return isActive() && stock > 0;
    }
}
