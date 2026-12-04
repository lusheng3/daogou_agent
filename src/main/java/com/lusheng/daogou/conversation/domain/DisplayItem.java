package com.lusheng.daogou.conversation.domain;

import java.math.BigDecimal;

/**
 * 某次回答中按位置展示的单张商品卡快照（position 从 1 开始，用于定位“第二款”）。
 */
public record DisplayItem(
        long id,
        String displayId,
        int position,
        long productId,
        String recommendedSkuId,
        String titleSnapshot,
        BigDecimal priceSnapshot,
        String recommendReason
) {
}
