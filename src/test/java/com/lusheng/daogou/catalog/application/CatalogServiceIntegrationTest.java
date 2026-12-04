package com.lusheng.daogou.catalog.application;

import com.lusheng.daogou.catalog.domain.Product;
import com.lusheng.daogou.catalog.domain.SkuResolutionResult;
import com.lusheng.daogou.catalog.domain.SkuResolutionStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class CatalogServiceIntegrationTest {

    @Autowired
    private CatalogService catalogService;

    @Test
    void enforcesHardConstraintsForCommuterHeadphonesUnder500ExcludingInEar() {
        CatalogFilterQuery query = new CatalogFilterQuery(
                "headphones",
                null,
                null,
                new BigDecimal("500"),
                true,
                Map.of(),
                Map.of("wearing_type", List.of("in_ear")),
                10
        );

        List<Product> results = catalogService.searchByStructuredFilters(query);
        List<Long> ids = results.stream().map(Product::productId).toList();

        assertThat(ids).containsExactly(101L, 102L, 103L);
        assertThat(ids).doesNotContain(104L, 105L);
    }

    @Test
    void verifiesRagCandidatesPreservingOrderAndDroppingOffShelfOrOverBudget() {
        CatalogFilterQuery hardConstraints = new CatalogFilterQuery(
                "running_shoes",
                null,
                null,
                new BigDecimal("800"),
                true,
                Map.of(),
                Map.of(),
                10
        );

        List<Product> verified = catalogService.verifyCandidates(
                List.of(999L, 892L, 891L, 888L),
                hardConstraints
        );

        assertThat(verified).extracting(Product::productId)
                .containsExactly(999L, 888L);
    }

    @Test
    void resolvesUniqueSkuAndDetectsAmbiguityOrOutOfStock() {
        // Only "黑色" on shoe 999 matches both 40码 and 42码 in stock -> AMBIGUOUS
        SkuResolutionResult ambiguousShoe = catalogService.resolveSku(999L, "黑色", null);
        assertThat(ambiguousShoe.status()).isEqualTo(SkuResolutionStatus.AMBIGUOUS);
        assertThat(ambiguousShoe.candidateSkus()).hasSize(2);

        // Only "黑色" on headphone 101 matches 标准版 and Pro双连版 -> AMBIGUOUS
        SkuResolutionResult ambiguousHeadphone = catalogService.resolveSku(101L, "黑色", null);
        assertThat(ambiguousHeadphone.status()).isEqualTo(SkuResolutionStatus.AMBIGUOUS);

        // Both "黑色" and "42码" on shoe 999 -> RESOLVED to SKU_999_BLK_42
        SkuResolutionResult resolved = catalogService.resolveSku(999L, "黑色", "42码");
        assertThat(resolved.status()).isEqualTo(SkuResolutionStatus.RESOLVED);
        assertThat(resolved.resolvedSku().skuId()).isEqualTo("SKU_999_BLK_42");

        // 43码 on shoe 999 has stock = 0 -> NOT_AVAILABLE
        SkuResolutionResult outOfStock = catalogService.resolveSku(999L, "黑色", "43码");
        assertThat(outOfStock.status()).isEqualTo(SkuResolutionStatus.NOT_AVAILABLE);

        // Off-shelf product 892 -> PRODUCT_OFF_SHELF
        SkuResolutionResult offShelf = catalogService.resolveSku(892L, "黑色", "42码");
        assertThat(offShelf.status()).isEqualTo(SkuResolutionStatus.PRODUCT_OFF_SHELF);
    }
}
