package com.lusheng.daogou.catalog.application;

import com.lusheng.daogou.catalog.domain.Category;
import com.lusheng.daogou.catalog.domain.Product;
import com.lusheng.daogou.catalog.domain.ProductSku;
import com.lusheng.daogou.catalog.domain.SkuResolutionResult;
import com.lusheng.daogou.catalog.domain.SkuResolutionStatus;
import com.lusheng.daogou.catalog.infrastructure.JdbcCatalogRepository;
import com.lusheng.daogou.common.error.BusinessException;
import com.lusheng.daogou.common.error.ErrorCode;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 商品目录领域应用服务：负责硬条件过滤、实时价格库存核验与可售 SKU 规格解析。
 */
@Service
public class CatalogService {

    private final JdbcCatalogRepository catalogRepository;

    public CatalogService(JdbcCatalogRepository catalogRepository) {
        this.catalogRepository = catalogRepository;
    }

    public List<Category> listCategories() {
        return catalogRepository.findAllCategories();
    }

    public List<Product> listAllOnSaleProducts() {
        return catalogRepository.findAllProducts(false);
    }

    public Optional<Product> findProductById(long productId) {
        return catalogRepository.findProductById(productId);
    }

    public Product getProductOrThrow(long productId) {
        return catalogRepository.findProductById(productId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Product not found: " + productId));
    }

    public List<ProductSku> listSkusByProductId(long productId) {
        getProductOrThrow(productId);
        return catalogRepository.findSkusByProductId(productId);
    }

    public Optional<ProductSku> findSkuById(String skuId) {
        return catalogRepository.findSkuById(skuId);
    }

    public List<Product> findProductsByIdsPreservingOrder(List<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return List.of();
        }
        Map<Long, Product> byId = catalogRepository.findProductsByIds(productIds).stream()
                .collect(Collectors.toMap(Product::productId, Function.identity()));
        return productIds.stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * 执行结构化硬条件过滤（品类、关键词、可购买 SKU 实时价格区间、库存状态、包含/排除属性）。
     */
    public List<Product> searchByStructuredFilters(CatalogFilterQuery query) {
        CatalogFilterQuery effective = query == null ? CatalogFilterQuery.defaultOnSale() : query;
        int limit = effective.limit() == null || effective.limit() <= 0 ? 50 : effective.limit();

        return catalogRepository.findAllProducts(false).stream()
                .filter(product -> matchesHardConstraints(product, effective))
                .filter(product -> matchesKeyword(product, effective.keyword()))
                .limit(limit)
                .toList();
    }

    /**
     * 供 RAG 混合召回后回源核验候选商品，保持输入排序并剔除下架、无货或违反硬条件的商品。
     */
    public List<Product> verifyCandidates(List<Long> candidateProductIds, CatalogFilterQuery hardConstraints) {
        if (candidateProductIds == null || candidateProductIds.isEmpty()) {
            return List.of();
        }
        CatalogFilterQuery effective = hardConstraints == null ? CatalogFilterQuery.defaultOnSale() : hardConstraints;
        return findProductsByIdsPreservingOrder(candidateProductIds).stream()
                .filter(product -> matchesHardConstraints(product, effective))
                .toList();
    }

    /**
     * 根据颜色与尺码/容量定位唯一可买 SKU；信息不足时返回 AMBIGUOUS 供 Agent 发起澄清。
     */
    public SkuResolutionResult resolveSku(long productId, String color, String sizeSpec) {
        Product product = getProductOrThrow(productId);
        if (!product.isOnSale()) {
            return new SkuResolutionResult(
                    SkuResolutionStatus.PRODUCT_OFF_SHELF,
                    product,
                    null,
                    List.of(),
                    "该商品当前已下架，无法购买"
            );
        }

        List<ProductSku> activeSkus = product.skus().stream()
                .filter(ProductSku::isActive)
                .toList();

        List<ProductSku> matchedActive = activeSkus.stream()
                .filter(sku -> matchesSpecToken(sku.color(), color))
                .filter(sku -> matchesSpecToken(sku.sizeSpec(), sizeSpec))
                .toList();

        List<ProductSku> purchasableMatches = matchedActive.stream()
                .filter(ProductSku::isPurchasable)
                .toList();

        if (purchasableMatches.size() == 1) {
            return new SkuResolutionResult(
                    SkuResolutionStatus.RESOLVED,
                    product,
                    purchasableMatches.getFirst(),
                    purchasableMatches,
                    "已定位唯一可买规格"
            );
        }

        if (purchasableMatches.size() > 1) {
            String options = purchasableMatches.stream()
                    .map(s -> s.color() + "/" + s.sizeSpec() + "(¥" + s.price() + ")")
                    .collect(Collectors.joining("、"));
            return new SkuResolutionResult(
                    SkuResolutionStatus.AMBIGUOUS,
                    product,
                    null,
                    purchasableMatches,
                    "存在多个可选规格，请确认具体颜色与尺码/版本：" + options
            );
        }

        List<ProductSku> allPurchasable = activeSkus.stream().filter(ProductSku::isPurchasable).toList();
        if (!matchedActive.isEmpty()) {
            return new SkuResolutionResult(
                    SkuResolutionStatus.NOT_AVAILABLE,
                    product,
                    null,
                    allPurchasable,
                    "所选规格当前缺货，可考虑其他有货规格"
            );
        }

        return new SkuResolutionResult(
                SkuResolutionStatus.NOT_AVAILABLE,
                product,
                null,
                allPurchasable,
                "未找到匹配该颜色或尺码的可售规格"
        );
    }

    private boolean matchesHardConstraints(Product product, CatalogFilterQuery query) {
        if (!product.isOnSale()) {
            return false;
        }
        if (query.categoryCode() != null && !query.categoryCode().isBlank()
                && !query.categoryCode().equalsIgnoreCase(product.categoryCode())) {
            return false;
        }

        List<ProductSku> candidateSkus = product.skus().stream()
                .filter(ProductSku::isActive)
                .filter(sku -> !query.inStockOnly() || sku.stock() > 0)
                .filter(sku -> query.priceMin() == null || sku.price().compareTo(query.priceMin()) >= 0)
                .filter(sku -> query.priceMax() == null || sku.price().compareTo(query.priceMax()) <= 0)
                .toList();

        if (candidateSkus.isEmpty()) {
            return false;
        }

        if (query.excludeAttributes() != null && !query.excludeAttributes().isEmpty()) {
            for (Map.Entry<String, List<String>> entry : query.excludeAttributes().entrySet()) {
                Set<String> productValues = splitAttrValues(product.attributes().get(entry.getKey()));
                for (String forbidden : entry.getValue()) {
                    if (forbidden != null && productValues.contains(forbidden.trim().toLowerCase(Locale.ROOT))) {
                        return false;
                    }
                }
            }
        }

        if (query.includeAttributes() != null && !query.includeAttributes().isEmpty()) {
            for (Map.Entry<String, List<String>> entry : query.includeAttributes().entrySet()) {
                Set<String> productValues = splitAttrValues(product.attributes().get(entry.getKey()));
                boolean anyMatch = entry.getValue().stream()
                        .filter(Objects::nonNull)
                        .map(v -> v.trim().toLowerCase(Locale.ROOT))
                        .anyMatch(productValues::contains);
                if (!anyMatch) {
                    return false;
                }
            }
        }

        return true;
    }

    private boolean matchesKeyword(Product product, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }
        String[] terms = keyword.trim().toLowerCase(Locale.ROOT).split("\\s+");
        String haystack = (product.title() + " " + product.brand() + " " + product.modelName() + " "
                + product.summary() + " " + String.join(" ", product.tags())).toLowerCase(Locale.ROOT);
        return Arrays.stream(terms).allMatch(haystack::contains);
    }

    private Set<String> splitAttrValues(String raw) {
        if (raw == null || raw.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(raw.split(","))
                .map(s -> s.trim().toLowerCase(Locale.ROOT))
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }

    private boolean matchesSpecToken(String skuValue, String requested) {
        if (requested == null || requested.isBlank()) {
            return true;
        }
        String normSku = normalizeSpec(skuValue);
        String normReq = normalizeSpec(requested);
        return normSku.equals(normReq) || normSku.contains(normReq) || normReq.contains(normSku);
    }

    private String normalizeSpec(String raw) {
        return raw == null ? "" : raw.trim()
                .toLowerCase(Locale.ROOT)
                .replace("色", "")
                .replace("鞋码", "")
                .replace("码", "")
                .replace(" ", "");
    }
}
