package com.lusheng.daogou.catalog.domain;

import java.util.List;

/**
 * 根据颜色与尺码/容量解析可购买 SKU 的结果。
 */
public record SkuResolutionResult(
        SkuResolutionStatus status,
        Product product,
        ProductSku resolvedSku,
        List<ProductSku> candidateSkus,
        String message
) {
}
