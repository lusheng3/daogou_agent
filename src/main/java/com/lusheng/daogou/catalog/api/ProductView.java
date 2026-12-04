package com.lusheng.daogou.catalog.api;

import com.lusheng.daogou.catalog.domain.Product;
import com.lusheng.daogou.catalog.domain.ProductSku;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 面向前端商城与导购商品卡片的商品视图 DTO。
 */
public record ProductView(
        long productId,
        String categoryCode,
        String title,
        String brand,
        String modelName,
        String shopName,
        String status,
        BigDecimal displayPrice,
        int totalStock,
        boolean inStock,
        String coverImage,
        String summary,
        Map<String, String> attributes,
        List<String> tags,
        List<ProductSku> skus
) {
    public static ProductView fromDomain(Product product) {
        BigDecimal displayPrice = product.lowestPurchasablePrice().orElse(product.minPrice());
        return new ProductView(
                product.productId(),
                product.categoryCode(),
                product.title(),
                product.brand(),
                product.modelName(),
                product.shopName(),
                product.status().name(),
                displayPrice,
                product.totalStock(),
                product.hasPurchasableSku(),
                product.coverImage(),
                product.summary(),
                product.attributes(),
                product.tags(),
                product.skus()
        );
    }
}
