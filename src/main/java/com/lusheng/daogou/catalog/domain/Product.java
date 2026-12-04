package com.lusheng.daogou.catalog.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 商品聚合模型（含结构化属性与实时 SKU 列表）。
 */
public record Product(
        long productId,
        String categoryCode,
        String title,
        String brand,
        String modelName,
        String shopName,
        ProductStatus status,
        BigDecimal minPrice,
        String coverImage,
        String summary,
        Map<String, String> attributes,
        List<String> tags,
        List<ProductSku> skus
) {
    public boolean isOnSale() {
        return status == ProductStatus.ON_SALE;
    }

    public int totalStock() {
        return skus.stream()
                .filter(ProductSku::isActive)
                .mapToInt(ProductSku::stock)
                .sum();
    }

    public boolean hasPurchasableSku() {
        return skus.stream().anyMatch(ProductSku::isPurchasable);
    }

    public Optional<BigDecimal> lowestPurchasablePrice() {
        return skus.stream()
                .filter(ProductSku::isPurchasable)
                .map(ProductSku::price)
                .min(BigDecimal::compareTo);
    }
}
